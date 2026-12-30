package org.unicornradio.app.enregistrement

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import org.json.JSONObject
import org.unicornradio.app.BuildConfig
import org.unicornradio.app.MainActivity
import org.unicornradio.app.R
import org.unicornradio.app.fichier.Fichiers
import org.unicornradio.app.lecture.Adresses
import org.unicornradio.app.modele.Station
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

/**
 * L'enregistrement lui-même (correctif 080) : une connexion à part au flux,
 * dont les octets sont recopiés tels quels dans le fichier (MP3, AAC, Ogg),
 * sans réencodage, donc sans perte. Indépendant de la lecture : on peut
 * écouter une autre station, ou caster, pendant qu'une station s'enregistre.
 * Plusieurs à la fois si l'on veut ; une seule par station.
 *
 * Le flux qui tombe : l'enregistrement reprend seul dans le même fichier,
 * toutes les cinq secondes ; le trou est compté (coupures, secondes
 * manquantes). Trois minutes sans retour : arrêt, ce qui est enregistré est
 * gardé, et la fiche dit « interrompu à … ». Le HLS (des morceaux de flux
 * listés) n'est pas encore pris : refusé d'emblée.
 */
class ServiceEnregistrement : Service() {

    companion object {
        private const val DEMARRER = "org.unicornradio.app.ENREGISTREMENT_DEMARRER"
        private const val ARRETER = "org.unicornradio.app.ENREGISTREMENT_ARRETER"
        private const val STATION = "station"
        private const val MINUTES = "minutes"
        private const val UUID = "uuid"
        private const val CANAL = "enregistrements"
        private const val CANAL_FIN = "enregistrement_fin"
        private const val NOTIF_EN_COURS = 4201

        private const val ESSAI_MS = 5_000L
        private const val ABANDON_MS = 3 * 60_000L

        /** Les enregistrements en cours, par station. */
        private val prises = ConcurrentHashMap<String, Prise>()

        /** Appelé sur le fil principal quand un enregistrement commence ou finit : l'écran se met à jour. */
        @Volatile
        var surChangement: (() -> Unit)? = null

        fun enregistre(uuid: String): Boolean = prises.containsKey(uuid)

        fun tient(id: Long): Boolean = prises.values.any { it.fiche.id == id }

        fun demarrer(ctx: Context, station: Station, minutes: Int) {
            try {
                ContextCompat.startForegroundService(
                    ctx,
                    Intent(ctx, ServiceEnregistrement::class.java).setAction(DEMARRER)
                        .putExtra(STATION, Enregistrements.versJson(station).toString())
                        .putExtra(MINUTES, minutes.coerceIn(1, Enregistrements.DUREE_MAX_MIN)),
                )
            } catch (e: Exception) {
                Log.w(Fichiers.JOURNAL, "enregistrement : service impossible à lancer : ${e.message}")
            }
        }

        fun arreter(ctx: Context, uuid: String? = null) {
            try {
                ctx.startService(Intent(ctx, ServiceEnregistrement::class.java).setAction(ARRETER).putExtra(UUID, uuid))
            } catch (e: Exception) {
                Log.w(Fichiers.JOURNAL, "enregistrement : arrêt impossible : ${e.message}")
            }
        }
    }

    private val main = Handler(Looper.getMainLooper())

    private inner class Prise(val station: Station, val finPrevue: Long) : Thread("enregistrement ${station.nom}") {
        @Volatile var fiche = Enregistrements.Fiche(
            id = System.currentTimeMillis(), station = station.nom, uuid = station.uuid,
            debut = System.currentTimeMillis(), fin = System.currentTimeMillis(), uri = null, enCours = true,
            stationJson = Enregistrements.versJson(station).toString(),
        )
        @Volatile var arret = false
        @Volatile private var connexion: HttpURLConnection? = null

        fun arreter() {
            arret = true
            connexion?.disconnect()
            interrupt()
        }

        override fun run() {
            Enregistrements.garderFiche(this@ServiceEnregistrement, fiche)
            var sortie: OutputStream? = null
            var uri: Uri? = null
            var tombeLe = 0L
            var derniereNote = 0L
            try {
                if (station.hls || station.url.substringBefore('?').lowercase().endsWith(".m3u8")) {
                    fiche = fiche.copy(erreur = "hls")
                    return
                }
                val tampon = ByteArray(16 * 1024)
                while (!arret && System.currentTimeMillis() < finPrevue) {
                    var entree: InputStream? = null
                    try {
                        val c = ouvrir()
                        connexion = c
                        val type = c.contentType?.substringBefore(';')?.trim()?.lowercase() ?: "audio/mpeg"
                        // Un son, ou des octets sans type que certains serveurs donnent ; pas une liste (M3U, PLS, HLS) ni une page.
                        val son = type.startsWith("audio/") || type == "application/ogg" || type == "application/octet-stream"
                        if (!son || type.contains("mpegurl") || type.contains("scpls")) {
                            if (sortie == null) {
                                fiche = fiche.copy(erreur = "format:$type")
                                return
                            }
                            throw IOException("type $type")
                        }
                        entree = c.inputStream
                        if (sortie == null) {
                            val nom = nomDuFichier(station.nom, fiche.debut, extension(type))
                            uri = Enregistrements.creerLeFichier(this@ServiceEnregistrement, nom, type) ?: run {
                                fiche = fiche.copy(erreur = "fichier")
                                return
                            }
                            sortie = contentResolver.openOutputStream(uri!!, "w") ?: run {
                                fiche = fiche.copy(erreur = "fichier")
                                return
                            }
                            fiche = fiche.copy(uri = uri.toString())
                            Log.i(Fichiers.JOURNAL, "enregistrement « ${station.nom} » : $type dans $nom")
                        }
                        if (tombeLe != 0L) {
                            fiche = fiche.copy(manqueMs = fiche.manqueMs + (System.currentTimeMillis() - tombeLe))
                            Log.i(Fichiers.JOURNAL, "enregistrement « ${station.nom} » : le flux est revenu")
                            tombeLe = 0L
                        }
                        while (!arret && System.currentTimeMillis() < finPrevue) {
                            val n = entree.read(tampon)
                            if (n < 0) throw IOException("fin du flux")
                            sortie!!.write(tampon, 0, n)
                            fiche = fiche.copy(octets = fiche.octets + n, fin = System.currentTimeMillis())
                            if (SystemClock.elapsedRealtime() - derniereNote > 30_000L) {
                                derniereNote = SystemClock.elapsedRealtime()
                                Enregistrements.garderFiche(this@ServiceEnregistrement, fiche)
                            }
                        }
                    } catch (e: IOException) {
                        if (arret) break
                        if (sortie == null && tombeLe == 0L) {
                            // Rien encore reçu : la station ne répond pas, on essaie encore un peu.
                            tombeLe = System.currentTimeMillis()
                        } else if (tombeLe == 0L) {
                            tombeLe = System.currentTimeMillis()
                            fiche = fiche.copy(coupures = fiche.coupures + 1)
                            Log.w(Fichiers.JOURNAL, "enregistrement « ${station.nom} » : coupure (${e.message})")
                        }
                        if (System.currentTimeMillis() - tombeLe > ABANDON_MS) {
                            if (sortie == null) fiche = fiche.copy(erreur = "injoignable")
                            else fiche = fiche.copy(interrompu = tombeLe, manqueMs = fiche.manqueMs + (System.currentTimeMillis() - tombeLe))
                            Log.w(Fichiers.JOURNAL, "enregistrement « ${station.nom} » : le flux n'est pas revenu, arrêt")
                            break
                        }
                        try { sleep(ESSAI_MS) } catch (i: InterruptedException) { break }
                    } finally {
                        try { entree?.close() } catch (e: IOException) { }
                        connexion?.disconnect()
                        connexion = null
                    }
                }
                // Arrêté pendant une coupure : le trou compte jusqu'à l'arrêt.
                if (tombeLe != 0L && fiche.interrompu == 0L && sortie != null) {
                    fiche = fiche.copy(manqueMs = fiche.manqueMs + (System.currentTimeMillis() - tombeLe))
                }
            } catch (e: Exception) {
                Log.w(Fichiers.JOURNAL, "enregistrement « ${station.nom} » : ${e.message}")
                if (sortie == null) fiche = fiche.copy(erreur = fiche.erreur ?: "injoignable")
            } finally {
                try { sortie?.close() } catch (e: IOException) { }
                uri?.let { Enregistrements.rendreVisible(this@ServiceEnregistrement, it) }
                fiche = fiche.copy(enCours = false, fin = if (fiche.octets > 0) fiche.fin else System.currentTimeMillis())
                Enregistrements.garderFiche(this@ServiceEnregistrement, fiche)
                main.post { finie(this) }
            }
        }

        /** Les redirections suivies par `Adresses` (comme pour le Cast), puis le flux, sans titres ICY mêlés au son. */
        private fun ouvrir(): HttpURLConnection {
            val adresse = Adresses.suivre(station.url)
            val c = (URL(adresse).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = true
                connectTimeout = 15_000
                readTimeout = 20_000
                setRequestProperty("User-Agent", "Unicorn-Radio/${BuildConfig.VERSION_NAME}")
            }
            val code = c.responseCode
            if (code !in 200..299) {
                c.disconnect()
                throw IOException("HTTP $code")
            }
            return c
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            DEMARRER -> {
                // Au premier plan tout de suite, comme Android l'exige d'un service lancé ainsi.
                premierPlan()
                val station = intent.getStringExtra(STATION)?.let { runCatching { Enregistrements.stationDe(JSONObject(it)) }.getOrNull() }
                val minutes = intent.getIntExtra(MINUTES, 60)
                if (station != null && !prises.containsKey(station.uuid)) {
                    val p = Prise(station, System.currentTimeMillis() + minutes * 60_000L)
                    prises[station.uuid] = p
                    Log.i(Fichiers.JOURNAL, "enregistrement « ${station.nom} » : début, $minutes min au plus")
                    p.start()
                    premierPlan()
                    surChangement?.invoke()
                }
            }
            ARRETER -> {
                val uuid = intent.getStringExtra(UUID)
                if (uuid == null) prises.values.forEach { it.arreter() } else prises[uuid]?.arreter()
            }
        }
        if (prises.isEmpty()) arreterLeService()
        return START_NOT_STICKY
    }

    private fun finie(p: Prise) {
        prises.remove(p.station.uuid, p)
        annoncerLaFin(p.fiche)
        surChangement?.invoke()
        if (prises.isEmpty()) arreterLeService() else premierPlan()
    }

    private fun arreterLeService() {
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        prises.values.forEach { it.arreter() }
        super.onDestroy()
    }

    // ---- Les notifications ----

    private fun canal() {
        val gestionnaire = getSystemService(NotificationManager::class.java)
        if (gestionnaire.getNotificationChannel(CANAL) == null) {
            gestionnaire.createNotificationChannel(
                NotificationChannel(CANAL, getString(R.string.enregistrement_canal), NotificationManager.IMPORTANCE_LOW),
            )
        }
    }

    private fun ouvrirLApplication(): PendingIntent = PendingIntent.getActivity(
        this, 0, Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    private fun heure(t: Long) = android.text.format.DateFormat.getTimeFormat(this).format(Date(t))

    /** La notification du premier plan : ce qui s'enregistre, depuis quand, jusqu'à quand ; « Arrêter ». */
    private fun premierPlan() {
        canal()
        val enCours = prises.values.toList()
        val texte = enCours.joinToString("\n") {
            getString(R.string.enregistrement_en_cours_texte, it.station.nom, heure(it.fiche.debut), heure(it.finPrevue))
        }
        val arreter = PendingIntent.getService(
            this, 1, Intent(this, ServiceEnregistrement::class.java).setAction(ARRETER),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val n: Notification = NotificationCompat.Builder(this, CANAL)
            .setSmallIcon(R.drawable.ic_licorne)
            .setContentTitle(getString(R.string.enregistrement_en_cours_titre))
            .setContentText(texte.substringBefore('\n'))
            .setStyle(NotificationCompat.BigTextStyle().bigText(texte))
            .setOngoing(true)
            .setContentIntent(ouvrirLApplication())
            .addAction(0, getString(R.string.enregistrement_arreter), arreter)
            .build()
        ServiceCompat.startForeground(
            this, NOTIF_EN_COURS, n,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC else 0,
        )
    }

    /**
     * Le canal de la fin, à part de celui de l'enregistrement en cours :
     * d'importance normale, pour qu'un bracelet ou une montre la reçoive
     * (une notification d'importance basse passe pour silencieuse), mais
     * sans son ni vibration, une programmation pouvant finir la nuit.
     */
    private fun canalDeLaFin() {
        val gestionnaire = getSystemService(NotificationManager::class.java)
        if (gestionnaire.getNotificationChannel(CANAL_FIN) == null) {
            gestionnaire.createNotificationChannel(
                NotificationChannel(CANAL_FIN, getString(R.string.enregistrement_fin_canal), NotificationManager.IMPORTANCE_DEFAULT).apply {
                    setSound(null, null)
                    enableVibration(false)
                },
            )
        }
    }

    /** La fin : terminé, avec ses coupures ou interrompu ; ou pourquoi rien n'a pu être enregistré. */
    private fun annoncerLaFin(f: Enregistrements.Fiche) {
        canalDeLaFin()
        val (titre, texte) = if (f.erreur != null || f.octets == 0L) {
            getString(R.string.enregistrement_echoue, f.station) to texteDeLErreur(this, f.erreur)
        } else {
            getString(R.string.enregistrement_termine, f.station) to (avertissement(this, f) ?: dureeTexte(f.fin - f.debut))
        }
        val n = NotificationCompat.Builder(this, CANAL_FIN)
            .setSmallIcon(R.drawable.ic_licorne)
            .setContentTitle(titre)
            .setContentText(texte)
            .setContentIntent(ouvrirLApplication())
            .setAutoCancel(true)
            .build()
        try {
            getSystemService(NotificationManager::class.java).notify((f.id % 100_000).toInt() + 5000, n)
        } catch (e: SecurityException) {
            Log.w(Fichiers.JOURNAL, "enregistrement : notification refusée : ${e.message}")
        }
    }
}

/** « FIP 2026-12-28 21-00.mp3 » : sans les caractères qu'un système de fichiers refuse. */
internal fun nomDuFichier(station: String, debut: Long, extension: String): String {
    val propre = station.replace(Regex("[\\\\/:*?\"<>|\\p{Cntrl}]"), " ").replace(Regex("\\s+"), " ").trim().take(60).ifEmpty { "Radio" }
    return "$propre ${SimpleDateFormat("yyyy-MM-dd HH-mm", Locale.ROOT).format(Date(debut))}.$extension"
}

internal fun extension(type: String): String = when {
    type.contains("aac") -> "aac"
    type.contains("ogg") || type.contains("opus") -> "ogg"
    type.contains("flac") -> "flac"
    type.contains("mp4") || type.contains("m4a") -> "m4a"
    else -> "mp3"
}

/** « 1 h 05 », « 12 min ». */
fun dureeTexte(ms: Long): String {
    val minutes = (ms / 60_000L).toInt().coerceAtLeast(0)
    return if (minutes < 60) "$minutes min" else String.format(Locale.ROOT, "%d h %02d", minutes / 60, minutes % 60)
}

/** « 2 coupures, environ 45 s manquantes », « Interrompu à 21:14, le flux n'est pas revenu » ; nul sans souci. */
fun avertissement(ctx: Context, f: Enregistrements.Fiche): String? {
    val morceaux = ArrayList<String>()
    if (f.coupures > 0) {
        val s = (f.manqueMs / 1000L).coerceAtLeast(1)
        val manque = if (s < 60) "$s s" else dureeTexte(s * 1000L)
        morceaux += ctx.resources.getQuantityString(R.plurals.enregistrement_coupures, f.coupures, f.coupures, manque)
    }
    if (f.interrompu > 0L) {
        morceaux += ctx.getString(R.string.enregistrement_interrompu, android.text.format.DateFormat.getTimeFormat(ctx).format(Date(f.interrompu)))
    }
    return morceaux.takeIf { it.isNotEmpty() }?.joinToString(" · ")
}

fun texteDeLErreur(ctx: Context, erreur: String?): String = when {
    erreur == "hls" -> ctx.getString(R.string.enregistrement_hls)
    erreur?.startsWith("format:") == true -> ctx.getString(R.string.enregistrement_format, erreur.removePrefix("format:"))
    erreur == "fichier" -> ctx.getString(R.string.enregistrement_fichier)
    else -> ctx.getString(R.string.enregistrement_injoignable)
}
