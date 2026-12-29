package org.unicornradio.app.enregistrement

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.util.Log
import org.json.JSONArray
import org.json.JSONObject
import org.unicornradio.app.fichier.Fichiers
import org.unicornradio.app.lecture.Reveil
import org.unicornradio.app.modele.Station
import java.util.Calendar

/**
 * L'enregistrement d'une station (correctif 080) : les programmations, sur
 * le modèle d'un magnétoscope, et les fiches des enregistrements faits.
 *
 * Une programmation : une station, une heure, une durée, des jours (aucun :
 * la prochaine fois que l'heure revient), une fois ou chaque semaine. Elle
 * est donnée à Android comme une alarme exacte (`setExactAndAllowWhileIdle`,
 * permis par `USE_EXACT_ALARM`) : à l'heure, `Recepteur` lance
 * `ServiceEnregistrement`, même en veille, et programme la fois suivante.
 * Pas `setAlarmClock` : l'icône du réveil dans la barre d'état annoncerait
 * un enregistrement comme un réveil.
 *
 * Les fichiers vont dans `Musique/Unicorn-Radio`, par le MediaStore : d'autres
 * lecteurs les voient, on les copie sur un PC. D'où Android 10 au moins ;
 * avant, il faudrait une permission de stockage de plus.
 */
object Enregistrements {

    const val ACTION = "org.unicornradio.app.ENREGISTRER"
    const val ID = "id"

    /** Quatre heures au plus : un oubli ne remplit pas le téléphone. */
    const val DUREE_MAX_MIN = 240

    const val DOSSIER = "Music/Unicorn-Radio"

    /** L'identifiant d'un enregistrement dans le lecteur : « enregistrement:<numéro> ». */
    const val PREFIXE = "enregistrement:"

    /**
     * Un enregistrement devient un élément du lecteur : ni station (pas de
     * titres ICY, pas d'annuaire), ni épisode (pas de position gardée). Le
     * nom de la station et la date pour titre.
     */
    fun versElement(f: Fiche, date: String): androidx.media3.common.MediaItem = androidx.media3.common.MediaItem.Builder()
        .setMediaId(PREFIXE + f.id)
        .setUri(f.uri)
        .setMediaMetadata(
            androidx.media3.common.MediaMetadata.Builder()
                .setTitle("${f.station} · $date")
                .setArtist(f.station)
                .setArtworkUri(org.unicornradio.app.lecture.LOGO_PAR_DEFAUT)
                .setMediaType(androidx.media3.common.MediaMetadata.MEDIA_TYPE_MUSIC)
                .build(),
        )
        .build()

    val possible: Boolean get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q

    data class Programmation(
        val id: Int,
        val station: Station,
        val heure: Int = 21,
        val minute: Int = 0,
        /** Les jours (`Calendar.MONDAY`…) ; aucun : la prochaine fois que l'heure revient. */
        val jours: Set<Int> = emptySet(),
        val minutes: Int = 60,
        val chaqueSemaine: Boolean = false,
        val actif: Boolean = true,
    )

    /**
     * Un enregistrement fait ou en cours. `fin` avance pendant l'enregistrement
     * (toutes les trente secondes) : si l'application est arrêtée en route,
     * c'est l'heure où il s'est interrompu.
     */
    data class Fiche(
        val id: Long,
        val station: String,
        val uuid: String,
        val debut: Long,
        val fin: Long,
        val uri: String?,
        val octets: Long = 0L,
        val coupures: Int = 0,
        val manqueMs: Long = 0L,
        /** L'heure où le flux est tombé sans revenir ; 0 sinon. */
        val interrompu: Long = 0L,
        /** Pourquoi rien n'a pu être enregistré : `hls`, `format:<type>`, `injoignable` ; nul sinon. */
        val erreur: String? = null,
        val enCours: Boolean = false,
        /** La fiche de la station, pour revenir à son direct depuis l'enregistrement. */
        val stationJson: String? = null,
    ) {
        val laStation: Station? get() = stationJson?.let { runCatching { stationDe(JSONObject(it)) }.getOrNull() }
    }

    private fun prefs(ctx: Context) = ctx.getSharedPreferences("enregistrements", Context.MODE_PRIVATE)

    // ---- Les programmations ----

    fun programmations(ctx: Context): List<Programmation> {
        val t = try { JSONArray(prefs(ctx).getString("programmations", "[]")) } catch (e: Exception) { JSONArray() }
        return (0 until t.length()).mapNotNull { t.optJSONObject(it)?.let(::programmationDe) }
    }

    fun programmation(ctx: Context, id: Int) = programmations(ctx).firstOrNull { it.id == id }

    fun nouvelId(ctx: Context): Int {
        val p = prefs(ctx)
        val id = maxOf(p.getInt("prochain_id", 1), (programmations(ctx).maxOfOrNull { it.id } ?: 0) + 1)
        p.edit().putInt("prochain_id", id + 1).apply()
        return id
    }

    /** Ajoute ou remplace, puis programme ou déprogramme ; l'heure du départ, ou `null`. */
    fun garder(ctx: Context, p: Programmation): Long? {
        val liste = programmations(ctx).toMutableList()
        val i = liste.indexOfFirst { it.id == p.id }
        val juste = p.copy(minutes = p.minutes.coerceIn(1, DUREE_MAX_MIN))
        if (i >= 0) liste[i] = juste else liste += juste
        ecrireProgrammations(ctx, liste)
        return if (juste.actif) programmer(ctx, juste) else { annuler(ctx, juste.id); null }
    }

    fun supprimer(ctx: Context, id: Int) {
        annuler(ctx, id)
        ecrireProgrammations(ctx, programmations(ctx).filter { it.id != id })
    }

    /** L'heure du prochain départ. */
    fun quand(p: Programmation, apres: Long = System.currentTimeMillis()): Long =
        Reveil.prochaine(p.heure, p.minute, p.jours, Calendar.getInstance().apply { timeInMillis = apres })

    fun programmer(ctx: Context, p: Programmation, apres: Long = System.currentTimeMillis()): Long? {
        val depart = quand(p, apres)
        return try {
            gestionnaire(ctx).setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, depart, declencheur(ctx, p.id))
            Log.i(Fichiers.JOURNAL, "enregistrement ${p.id} « ${p.station.nom} » : programmé pour ${java.util.Date(depart)}")
            depart
        } catch (e: SecurityException) {
            Log.w(Fichiers.JOURNAL, "enregistrement ${p.id} : Android refuse l'alarme exacte : ${e.message}")
            null
        }
    }

    private fun annuler(ctx: Context, id: Int) = gestionnaire(ctx).cancel(declencheur(ctx, id))

    /** Tout redonner à Android : au démarrage du téléphone, à l'ouverture de l'application. */
    fun toutProgrammer(ctx: Context) {
        if (!Reveil.peutProgrammer(ctx)) return
        for (p in programmations(ctx).filter { it.actif }) programmer(ctx, p)
    }

    private fun ecrireProgrammations(ctx: Context, liste: List<Programmation>) {
        val t = JSONArray()
        liste.forEach { t.put(versJson(it)) }
        prefs(ctx).edit().putString("programmations", t.toString()).apply()
    }

    private fun gestionnaire(ctx: Context) = ctx.getSystemService(AlarmManager::class.java)

    private fun declencheur(ctx: Context, id: Int): PendingIntent = PendingIntent.getBroadcast(
        ctx, id,
        Intent(ctx, Recepteur::class.java).setAction(ACTION).putExtra(ID, id),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    // ---- Les fiches ----

    /**
     * Les enregistrements, le plus récent en tête. Un « en cours » que le
     * service ne tient plus (l'application arrêtée en route) est clos à sa
     * dernière heure connue, et son fichier rendu visible.
     */
    fun fiches(ctx: Context): List<Fiche> {
        val t = try { JSONArray(prefs(ctx).getString("fiches", "[]")) } catch (e: Exception) { JSONArray() }
        val lues = (0 until t.length()).mapNotNull { t.optJSONObject(it)?.let(::ficheDe) }
        val orphelines = lues.filter { it.enCours && !ServiceEnregistrement.tient(it.id) }
        if (orphelines.isEmpty()) return lues.sortedByDescending { it.debut }
        orphelines.forEach { f -> f.uri?.let { rendreVisible(ctx, Uri.parse(it)) } }
        val closes = lues.map { f -> if (f in orphelines) f.copy(enCours = false, interrompu = f.fin) else f }
        ecrireFiches(ctx, closes)
        return closes.sortedByDescending { it.debut }
    }

    @Synchronized
    fun garderFiche(ctx: Context, f: Fiche) {
        val t = try { JSONArray(prefs(ctx).getString("fiches", "[]")) } catch (e: Exception) { JSONArray() }
        val liste = (0 until t.length()).mapNotNull { t.optJSONObject(it)?.let(::ficheDe) }.toMutableList()
        val i = liste.indexOfFirst { it.id == f.id }
        if (i >= 0) liste[i] = f else liste += f
        ecrireFiches(ctx, liste)
    }

    /** La fiche et son fichier. */
    fun supprimerFiche(ctx: Context, f: Fiche) {
        f.uri?.let { u ->
            try {
                ctx.contentResolver.delete(Uri.parse(u), null, null)
            } catch (e: Exception) {
                Log.w(Fichiers.JOURNAL, "enregistrement : fichier non supprimé : ${e.message}")
            }
        }
        val reste = fiches(ctx).filter { it.id != f.id }
        ecrireFiches(ctx, reste)
    }

    private fun ecrireFiches(ctx: Context, liste: List<Fiche>) {
        val t = JSONArray()
        liste.forEach { t.put(versJson(it)) }
        prefs(ctx).edit().putString("fiches", t.toString()).commit()
    }

    // ---- Les fichiers ----

    /** Un fichier neuf dans `Musique/Unicorn-Radio`, caché aux autres tant qu'il s'écrit. */
    fun creerLeFichier(ctx: Context, nom: String, type: String): Uri? {
        if (!possible) return null
        val valeurs = ContentValues().apply {
            put(MediaStore.Audio.Media.DISPLAY_NAME, nom)
            put(MediaStore.Audio.Media.MIME_TYPE, type)
            put(MediaStore.Audio.Media.RELATIVE_PATH, DOSSIER)
            put(MediaStore.Audio.Media.IS_PENDING, 1)
        }
        return try {
            ctx.contentResolver.insert(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, valeurs)
        } catch (e: Exception) {
            Log.w(Fichiers.JOURNAL, "enregistrement : fichier impossible à créer : ${e.message}")
            null
        }
    }

    fun rendreVisible(ctx: Context, uri: Uri) {
        if (!possible) return
        try {
            ctx.contentResolver.update(uri, ContentValues().apply { put(MediaStore.Audio.Media.IS_PENDING, 0) }, null, null)
        } catch (e: Exception) {
            Log.w(Fichiers.JOURNAL, "enregistrement : fichier non publié : ${e.message}")
        }
    }

    // ---- Le texte ----

    fun versJson(s: Station): JSONObject = JSONObject()
        .put("uuid", s.uuid).put("nom", s.nom).put("url", s.url)
        .put("logo", s.logo ?: JSONObject.NULL).put("hls", s.hls)
        .put("pays", s.paysCode ?: JSONObject.NULL)

    fun stationDe(o: JSONObject): Station? {
        val url = o.optString("url").ifBlank { return null }
        return Station(
            uuid = o.optString("uuid"), nom = o.optString("nom"), url = url,
            paysCode = if (o.isNull("pays")) null else o.optString("pays"),
            pays = null, page = null,
            logo = if (o.isNull("logo")) null else o.optString("logo"),
            etiquettes = null, langue = null, codec = null, debit = null, votes = null,
            hls = o.optBoolean("hls"), ordre = 0,
        )
    }

    private fun versJson(p: Programmation) = JSONObject()
        .put("id", p.id).put("station", versJson(p.station))
        .put("heure", p.heure).put("minute", p.minute).put("jours", JSONArray(p.jours.sorted()))
        .put("minutes", p.minutes).put("chaque_semaine", p.chaqueSemaine).put("actif", p.actif)

    private fun programmationDe(o: JSONObject): Programmation? {
        val station = o.optJSONObject("station")?.let(::stationDe) ?: return null
        val jours = o.optJSONArray("jours")?.let { t -> (0 until t.length()).map { t.optInt(it) }.filter { it in 1..7 }.toSet() } ?: emptySet()
        return Programmation(
            id = o.optInt("id"), station = station, heure = o.optInt("heure", 21), minute = o.optInt("minute"),
            jours = jours, minutes = o.optInt("minutes", 60).coerceIn(1, DUREE_MAX_MIN),
            chaqueSemaine = o.optBoolean("chaque_semaine"), actif = o.optBoolean("actif", true),
        )
    }

    private fun versJson(f: Fiche) = JSONObject()
        .put("id", f.id).put("station", f.station).put("uuid", f.uuid)
        .put("debut", f.debut).put("fin", f.fin).put("uri", f.uri ?: JSONObject.NULL)
        .put("octets", f.octets).put("coupures", f.coupures).put("manque_ms", f.manqueMs)
        .put("interrompu", f.interrompu).put("erreur", f.erreur ?: JSONObject.NULL).put("en_cours", f.enCours)
        .put("station_fiche", f.stationJson ?: JSONObject.NULL)

    private fun ficheDe(o: JSONObject) = Fiche(
        id = o.optLong("id"), station = o.optString("station"), uuid = o.optString("uuid"),
        debut = o.optLong("debut"), fin = o.optLong("fin"),
        uri = if (o.isNull("uri")) null else o.optString("uri"),
        octets = o.optLong("octets"), coupures = o.optInt("coupures"), manqueMs = o.optLong("manque_ms"),
        interrompu = o.optLong("interrompu"), erreur = if (o.isNull("erreur")) null else o.optString("erreur"),
        enCours = o.optBoolean("en_cours"),
        stationJson = if (o.isNull("station_fiche")) null else o.optString("station_fiche").ifBlank { null },
    )

    /** L'heure venue : le service enregistre, et la fois suivante est programmée (ou la programmation s'éteint). */
    class Recepteur : BroadcastReceiver() {
        override fun onReceive(ctx: Context, intention: Intent) {
            if (intention.action != ACTION) return
            val id = intention.getIntExtra(ID, -1)
            val p = programmation(ctx, id) ?: return
            if (!p.actif) return
            Log.i(Fichiers.JOURNAL, "enregistrement $id « ${p.station.nom} » : départ")
            ServiceEnregistrement.demarrer(ctx, p.station, p.minutes)
            if (p.chaqueSemaine && p.jours.isNotEmpty()) {
                programmer(ctx, p, System.currentTimeMillis() + 60_000L)
            } else {
                garder(ctx, p.copy(actif = false))
            }
        }
    }
}
