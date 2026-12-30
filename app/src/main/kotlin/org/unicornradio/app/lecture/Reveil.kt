package org.unicornradio.app.lecture

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.content.ContextCompat
import org.json.JSONArray
import org.json.JSONObject
import org.unicornradio.app.MainActivity
import org.unicornradio.app.fichier.Fichiers
import org.unicornradio.app.modele.Station
import java.text.DateFormatSymbols
import java.util.Calendar
import java.util.Locale

/**
 * Les réveils et les comptes à rebours : autant qu'on veut, chacun son nom,
 * son heure et ses jours ou sa durée, son son (une station, ou une sonnerie
 * du téléphone), son volume progressif, son interrupteur. Sans nom, il sert
 * une fois et disparaît.
 *
 * Chacun est programmé comme un réveil (`setAlarmClock`), sous son propre
 * numéro : Android l'annonce dans la barre d'état, le déclenche à l'heure
 * même en veille, et permet au service de lecture de démarrer depuis
 * l'arrière-plan. Avec une station, le départ est deux minutes avant l'heure
 * dite, en muet, le temps que la publicité du début passe ; avec une
 * sonnerie, à l'heure. `Recepteur` lance le service (`ServiceLecture.sonner`)
 * et programme la fois suivante ; au démarrage du téléphone, après une mise
 * à jour ou un changement d'heure, il reprogramme tout.
 */
object Reveil {

    const val ACTION = "org.unicornradio.app.REVEIL"
    /** Dans l'intention : l'heure dite, en millisecondes. */
    const val HEURE_DITE = "heure_dite"
    /** Dans l'intention du service : l'alarme entière, en texte (une sans-nom n'est déjà plus dans la liste). */
    const val ALARME = "alarme"
    /** Dans l'intention : le numéro de l'alarme. */
    const val ID = "id"

    /**
     * Avec une station, le départ deux minutes avant l'heure, en muet : la
     * publicité du début passe sans être entendue. Un compte à rebours plus
     * court part tout de suite, et sonne quand même à son heure.
     */
    const val AVANCE_MS = 120_000L

    enum class Genre { REVEIL, COMPTE }

    /** Ce qui sonne : une de mes stations, ou une sonnerie du téléphone (son adresse, son titre). */
    sealed class Son {
        data class DeStation(val station: Station) : Son()
        data class Sonnerie(val uri: String, val titre: String) : Son()
    }

    /**
     * « Si jour férié » (France), pour un réveil qui revient : comme
     * d'habitude (les jours cochés décident), ne pas sonner (jamais un jour
     * férié), sonner aussi (tous les jours fériés, en plus des jours cochés).
     */
    enum class SiFerie { HABITUDE, PAS, AUSSI }

    /**
     * Un réveil (heure, minute, jours ; aucun jour, une fois) ou un compte à
     * rebours (minutes ; `fin` quand il est lancé). `nom` nul : sans nom, il
     * sert une fois. `actif` : le réveil en marche, le compte lancé.
     */
    data class Alarme(
        val id: Int,
        val genre: Genre,
        val nom: String?,
        val heure: Int = 7,
        val minute: Int = 0,
        val jours: Set<Int> = emptySet(),
        val minutes: Int = 20,
        val son: Son,
        val progressif: Boolean = true,
        val actif: Boolean = false,
        val fin: Long = 0L,
        /** Un réveil : la sonnerie sautée (« Ne pas sonner cette fois »), son heure dite ; 0 sinon. */
        val saute: Long = 0L,
        /** La radio de secours, quand la station ne joue pas ; sans elle, la sonnerie du téléphone. */
        val secours: Station? = null,
        /** Un jour férié : comme d'habitude, pas de sonnerie, ou sonner aussi. */
        val siFerie: SiFerie = SiFerie.HABITUDE,
        /** Prévenir un bracelet ou une montre quand il sonne (082). */
        val bracelet: Boolean = true,
    )

    private fun prefs(ctx: Context) = ctx.getSharedPreferences("reveil", Context.MODE_PRIVATE)

    // ---- La liste ----

    fun alarmes(ctx: Context): List<Alarme> {
        migrer(ctx)
        val t = try { JSONArray(prefs(ctx).getString("alarmes", "[]")) } catch (e: Exception) { JSONArray() }
        return (0 until t.length()).mapNotNull { t.optJSONObject(it)?.let(::alarmeDe) }
    }

    fun alarmes(ctx: Context, genre: Genre) = alarmes(ctx).filter { it.genre == genre }

    fun alarme(ctx: Context, id: Int) = alarmes(ctx).firstOrNull { it.id == id }

    /** Ajoute ou remplace (même numéro), puis programme ou déprogramme selon l'interrupteur. */
    fun garder(ctx: Context, a: Alarme): Long? {
        val liste = alarmes(ctx).toMutableList()
        val i = liste.indexOfFirst { it.id == a.id }
        if (i >= 0) liste[i] = a else liste += a
        ecrire(ctx, liste)
        val quand = if (a.actif) programmer(ctx, a) else { annuler(ctx, a.id); null }
        Annonces.rafraichir(ctx)
        return quand
    }

    fun supprimer(ctx: Context, id: Int) {
        annuler(ctx, id)
        ecrire(ctx, alarmes(ctx).filter { it.id != id })
        Annonces.rafraichir(ctx)
    }

    /** Un numéro libre, pour une nouvelle alarme. */
    fun nouvelId(ctx: Context): Int {
        val p = prefs(ctx)
        val id = maxOf(p.getInt("prochain_id", 10), (alarmes(ctx).maxOfOrNull { it.id } ?: 0) + 1)
        p.edit().putInt("prochain_id", id + 1).apply()
        return id
    }

    /**
     * L'interrupteur : un réveil en marche ou arrêté ; un compte à rebours
     * lancé maintenant ou annulé. L'heure dite, ou `null` si rien n'est
     * programmé. Un sans-nom arrêté disparaît.
     */
    fun basculer(ctx: Context, id: Int, enMarche: Boolean): Long? {
        val a = alarme(ctx, id) ?: return null
        if (!enMarche && a.nom == null) {
            supprimer(ctx, id)
            return null
        }
        val nouvelle = when {
            !enMarche -> a.copy(actif = false, fin = 0L)
            a.genre == Genre.COMPTE -> a.copy(actif = true, fin = System.currentTimeMillis() + a.minutes * 60_000L)
            else -> a.copy(actif = true, saute = 0L)
        }
        return garder(ctx, nouvelle)
    }

    /** Le dernier son choisi, proposé pour la nouvelle alarme suivante. */
    fun dernierSon(ctx: Context): Son? =
        prefs(ctx).getString("dernier_son", null)?.let { try { sonDe(JSONObject(it)) } catch (e: Exception) { null } }

    fun noterLeSon(ctx: Context, son: Son) {
        prefs(ctx).edit().putString("dernier_son", versJson(son).toString()).apply()
    }

    /** La dernière radio de secours choisie, proposée à une nouvelle alarme comme le dernier son. */
    fun dernierSecours(ctx: Context): Station? =
        prefs(ctx).getString("dernier_secours", null)?.let { try { stationDe(JSONObject(it)) } catch (e: Exception) { null } }

    fun noterLeSecours(ctx: Context, station: Station?) {
        prefs(ctx).edit().apply {
            if (station == null) remove("dernier_secours") else putString("dernier_secours", versJson(station).toString())
        }.apply()
    }

    private fun ecrire(ctx: Context, liste: List<Alarme>) {
        val t = JSONArray()
        liste.forEach { t.put(versJson(it)) }
        prefs(ctx).edit().putString("alarmes", t.toString()).apply()
    }

    // ---- La programmation ----

    /** Vrai si Android laisse programmer un réveil à la minute (Android 12 permet de le retirer). */
    fun peutProgrammer(ctx: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S || gestionnaire(ctx).canScheduleExactAlarms()

    /** L'heure dite de la prochaine sonnerie de cette alarme, après `apres`. */
    fun quand(a: Alarme, apres: Long = System.currentTimeMillis()): Long =
        if (a.genre == Genre.COMPTE) a.fin
        else prochaine(a.heure, a.minute, a.jours, Calendar.getInstance().apply { timeInMillis = apres }, a.siFerie)

    /** Comme `quand`, la sonnerie sautée (« Ne pas sonner cette fois ») passée : celle d'après. */
    fun quandApresLeSaut(a: Alarme, apres: Long = System.currentTimeMillis()): Long {
        val q = quand(a, apres)
        return if (a.genre == Genre.REVEIL && a.saute >= q) quand(a, a.saute + 1_000) else q
    }

    /**
     * « Ne pas sonner cette fois » : la prochaine sonnerie sautée, le réveil
     * garde les suivantes. Un réveil qui ne sonne qu'une fois s'arrête ;
     * sans nom, il disparaît.
     */
    fun sauter(ctx: Context, id: Int) {
        val a = alarme(ctx, id) ?: return
        when {
            a.nom == null -> supprimer(ctx, id)
            a.jours.isEmpty() -> garder(ctx, a.copy(actif = false))
            else -> garder(ctx, a.copy(saute = quandApresLeSaut(a)))
        }
    }

    /** Programme l'alarme auprès d'Android ; l'heure dite, ou `null` si Android refuse ou si c'est passé. */
    fun programmer(ctx: Context, a: Alarme, apres: Long = System.currentTimeMillis()): Long? {
        val quand = quandApresLeSaut(a, apres)
        if (quand <= System.currentTimeMillis()) return null
        val avance = if (a.son is Son.DeStation) AVANCE_MS else 0L
        val depart = maxOf(quand - avance, System.currentTimeMillis() + 1_000)
        val voir = PendingIntent.getActivity(
            ctx, 1, Intent(ctx, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        return try {
            gestionnaire(ctx).setAlarmClock(AlarmManager.AlarmClockInfo(depart, voir), declencheur(ctx, a.id, quand))
            Log.i(Fichiers.JOURNAL, "alarme ${a.id} « ${a.nom ?: "sans nom"} » : programmée pour ${java.util.Date(quand)}")
            quand
        } catch (e: SecurityException) {
            Log.w(Fichiers.JOURNAL, "alarme ${a.id} : Android refuse le réveil à la minute : ${e.message}")
            null
        }
    }

    private fun annuler(ctx: Context, id: Int) = gestionnaire(ctx).cancel(declencheur(ctx, id))

    /** Tout reprogrammer : au démarrage, après une mise à jour, l'heure changée. Les comptes passés s'éteignent. */
    fun toutProgrammer(ctx: Context) {
        for (a in alarmes(ctx).filter { it.actif }) {
            if (a.genre == Genre.COMPTE && a.fin <= System.currentTimeMillis()) {
                if (a.nom == null) supprimer(ctx, a.id) else garder(ctx, a.copy(actif = false, fin = 0L))
            } else {
                programmer(ctx, a)
            }
        }
        Annonces.rafraichir(ctx)
    }

    /**
     * À l'ouverture de l'application : redonner à Android ce que dit la
     * liste, au cas où il l'aurait perdu (un redémarrage dont l'application
     * n'a pas été prévenue). Programmer de nouveau une alarme déjà connue la
     * remplace par elle-même. Sauf celles dont le départ est passé ou
     * imminent (la station qui démarre deux minutes avant, en muet) : elles
     * sont en cours, les reprogrammer les ferait partir une seconde fois.
     */
    fun toutReprogrammer(ctx: Context) {
        if (!peutProgrammer(ctx)) return
        val maintenant = System.currentTimeMillis()
        for (a in alarmes(ctx).filter { it.actif }) {
            if (a.genre == Genre.COMPTE && a.fin <= maintenant) continue
            val avance = if (a.son is Son.DeStation) AVANCE_MS else 0L
            if (quandApresLeSaut(a, maintenant) - avance <= maintenant + 5_000) continue
            programmer(ctx, a, maintenant)
        }
    }

    /** La prochaine heure, aujourd'hui si elle n'est pas passée, un jour choisi s'il y en a. */
    fun prochaine(heure: Int, minute: Int, jours: Set<Int>, maintenant: Calendar, siFerie: SiFerie = SiFerie.HABITUDE): Long {
        val c = (maintenant.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, heure)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (!c.after(maintenant)) c.add(Calendar.DAY_OF_YEAR, 1)
        // Un jour coché, sauf férié avec « Ne pas sonner » ; un férié aussi avec « Sonner aussi ».
        if (jours.isNotEmpty()) {
            var n = 0
            while (!sonneLe(c, jours, siFerie) && n++ < 400) c.add(Calendar.DAY_OF_YEAR, 1)
        }
        return c.timeInMillis
    }

    private fun sonneLe(c: Calendar, jours: Set<Int>, siFerie: SiFerie): Boolean {
        val coche = c.get(Calendar.DAY_OF_WEEK) in jours
        if (siFerie == SiFerie.HABITUDE) return coche
        if (!Feries.estFerie(c)) return coche
        return siFerie == SiFerie.AUSSI
    }

    // ---- Les textes ----

    /** « 07:00 ». */
    fun heureTexte(heure: Int, minute: Int): String = String.format(Locale.ROOT, "%02d:%02d", heure, minute)

    /** « lun. mar. mer. jeu. ven., sauf fériés », ou `uneFois` sans jour. */
    fun joursTexte(ctx: Context, jours: Set<Int>, uneFois: String, siFerie: SiFerie = SiFerie.HABITUDE): String {
        if (jours.isEmpty()) return uneFois
        val noms = DateFormatSymbols.getInstance(ctx.resources.configuration.locales[0] ?: Locale.getDefault()).shortWeekdays
        val semaine = JOURS.filter { it in jours }.joinToString(" ") { noms[it] }
        return semaine + when (siFerie) {
            SiFerie.HABITUDE -> ""
            SiFerie.PAS -> ctx.getString(org.unicornradio.app.R.string.reveil_sauf_feries)
            SiFerie.AUSSI -> ctx.getString(org.unicornradio.app.R.string.reveil_et_feries)
        }
    }

    /** Le choix « Si jour férié », en clair. */
    fun siFerieTexte(ctx: Context, siFerie: SiFerie): String = ctx.getString(when (siFerie) {
        SiFerie.HABITUDE -> org.unicornradio.app.R.string.si_ferie_habitude
        SiFerie.PAS -> org.unicornradio.app.R.string.si_ferie_pas
        SiFerie.AUSSI -> org.unicornradio.app.R.string.si_ferie_aussi
    })

    /** « 20 min », « 1 h », « 1 h 45 ». */
    fun dureeTexte(minutes: Int): String = when {
        minutes < 60 -> "$minutes min"
        minutes % 60 == 0 -> "${minutes / 60} h"
        else -> String.format(Locale.ROOT, "%d h %02d", minutes / 60, minutes % 60)
    }

    fun sonTexte(son: Son): String = when (son) {
        is Son.DeStation -> son.station.nom
        is Son.Sonnerie -> son.titre
    }

    /** Les jours dans l'ordre d'une semaine qui commence le lundi. */
    val JOURS = listOf(
        Calendar.MONDAY, Calendar.TUESDAY, Calendar.WEDNESDAY, Calendar.THURSDAY,
        Calendar.FRIDAY, Calendar.SATURDAY, Calendar.SUNDAY,
    )

    // ---- Le stockage ----

    private fun gestionnaire(ctx: Context) = ctx.getSystemService(AlarmManager::class.java)

    /** Une intention par alarme, sous son numéro : toutes se programment côte à côte. */
    private fun declencheur(ctx: Context, id: Int, heureDite: Long = 0L): PendingIntent = PendingIntent.getBroadcast(
        ctx, id,
        Intent(ctx, Recepteur::class.java).setAction(ACTION).putExtra(HEURE_DITE, heureDite).putExtra(ID, id),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    private fun versJson(a: Alarme) = JSONObject()
        .put("id", a.id).put("genre", a.genre.name).put("nom", a.nom ?: JSONObject.NULL)
        .put("heure", a.heure).put("minute", a.minute).put("jours", JSONArray(a.jours.sorted()))
        .put("si_ferie", a.siFerie.name)
        .put("minutes", a.minutes).put("son", versJson(a.son))
        .put("progressif", a.progressif).put("bracelet", a.bracelet).put("actif", a.actif).put("fin", a.fin).put("saute", a.saute)
        .put("secours", a.secours?.let { versJson(it) } ?: JSONObject.NULL)

    /** L'alarme lue depuis son texte (l'intention du service). */
    fun alarmeDe(texte: String?): Alarme? = texte?.let { try { alarmeDe(JSONObject(it)) } catch (e: Exception) { null } }

    private fun alarmeDe(o: JSONObject): Alarme? {
        val son = o.optJSONObject("son")?.let(::sonDe) ?: return null
        val semaine = o.optJSONArray("jours")?.let { t -> (0 until t.length()).map { t.optInt(it) }.filter { it in 1..7 }.toSet() } ?: emptySet()
        // Avant « Si jour férié » : la case des fériés (cochée, sonner aussi ; décochée, ne pas
        // sonner), et avant elle, comme dimanche. Le même comportement qu'avant, à l'identique.
        val siFerie = when {
            o.has("si_ferie") -> SiFerie.entries.firstOrNull { it.name == o.optString("si_ferie") } ?: SiFerie.HABITUDE
            o.has("feries") -> if (o.optBoolean("feries")) SiFerie.AUSSI else SiFerie.PAS
            else -> ancienSiFerie(semaine)
        }
        return Alarme(
            id = o.optInt("id"),
            genre = if (o.optString("genre") == Genre.COMPTE.name) Genre.COMPTE else Genre.REVEIL,
            nom = if (o.isNull("nom")) null else o.optString("nom").ifBlank { null },
            heure = o.optInt("heure", 7), minute = o.optInt("minute"), jours = semaine, siFerie = siFerie,
            minutes = o.optInt("minutes", 20).coerceAtLeast(1), son = son,
            progressif = o.optBoolean("progressif", true), bracelet = o.optBoolean("bracelet", true), actif = o.optBoolean("actif"), fin = o.optLong("fin"),
            saute = o.optLong("saute"),
            secours = o.optJSONObject("secours")?.let(::stationDe),
        )
    }

    /** Une alarme d'avant les fériés : elle sonnait un jour férié si dimanche était coché. */
    private fun ancienSiFerie(semaine: Set<Int>) = if (Calendar.SUNDAY in semaine) SiFerie.AUSSI else SiFerie.PAS

    private fun versJson(son: Son): JSONObject = when (son) {
        is Son.DeStation -> JSONObject().put("type", "station").put("station", versJson(son.station))
        is Son.Sonnerie -> JSONObject().put("type", "sonnerie").put("uri", son.uri).put("titre", son.titre)
    }

    private fun sonDe(o: JSONObject): Son? = when (o.optString("type")) {
        "station" -> o.optJSONObject("station")?.let(::stationDe)?.let { Son.DeStation(it) }
        "sonnerie" -> o.optString("uri").ifBlank { null }?.let { Son.Sonnerie(it, o.optString("titre")) }
        else -> null
    }

    private fun versJson(s: Station) = JSONObject()
        .put("uuid", s.uuid).put("nom", s.nom).put("url", s.url)
        .put("logo", s.logo ?: JSONObject.NULL).put("hls", s.hls)
        .put("pays", s.paysCode ?: JSONObject.NULL)

    private fun stationDe(o: JSONObject): Station? {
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

    /**
     * Les essais d'avant gardaient un seul réveil (en un objet « reglage »,
     * puis réglage par réglage) et des comptes à rebours nommés à part :
     * repris une fois en alarmes, le réveil sous le nom « Réveil ».
     */
    private fun migrer(ctx: Context) {
        val p = prefs(ctx)
        if (p.contains("alarmes")) return
        val liste = ArrayList<Alarme>()
        var id = 10
        try {
            val ancien = p.getString("reglage", null)?.let { JSONObject(it) }
            val station = (ancien?.optJSONObject("station") ?: p.getString("station", null)?.let { JSONObject(it) })?.let(::stationDe)
            val heure = ancien?.optInt("heure") ?: p.getInt("heure", -1)
            val minute = ancien?.optInt("minute") ?: p.getInt("minute", 0)
            val jours = (ancien?.optJSONArray("jours") ?: p.getString("jours", null)?.let { JSONArray(it) })
                ?.let { t -> (0 until t.length()).map { t.optInt(it) }.toSet() } ?: JOURS.take(5).toSet()
            if (station != null && heure >= 0) {
                liste += Alarme(id++, Genre.REVEIL, "Réveil", heure, minute, jours, son = Son.DeStation(station), actif = p.getBoolean("actif", false),
                    siFerie = ancienSiFerie(jours))
            }
            if (station != null) {
                val comptes = JSONArray(p.getString("comptes", "[]"))
                for (i in 0 until comptes.length()) {
                    val c = comptes.optJSONObject(i) ?: continue
                    val nom = c.optString("nom").takeIf { it.isNotBlank() } ?: continue
                    liste += Alarme(id++, Genre.COMPTE, nom, minutes = c.optInt("minutes", 20).coerceAtLeast(1), son = Son.DeStation(station))
                }
                p.edit().putString("dernier_son", versJson(Son.DeStation(station)).toString()).apply()
            }
        } catch (e: Exception) {
            Log.w(Fichiers.JOURNAL, "alarmes : reprise des anciens réglages impossible : ${e.message}")
        }
        // Les anciennes intentions, numéros 0 et 1, ne servent plus.
        for (vieux in 0..1) gestionnaire(ctx).cancel(declencheur(ctx, vieux))
        p.edit()
            .remove("reglage").remove("station").remove("heure").remove("minute").remove("jours").remove("actif")
            .remove("comptes").remove("compte_fin").remove("compte_nom")
            .putInt("prochain_id", id)
            .apply()
        ecrire(ctx, liste)
        toutProgrammer(ctx)
    }

    /** L'heure du dernier démarrage du téléphone dont l'application a été prévenue. */
    private const val DEMARRAGE_RECU = "demarrage_recu"
    /** Le dernier démarrage déjà signalé comme manqué : une fois par démarrage. */
    private const val DEMARRAGE_SIGNALE = "demarrage_signale"
    /** Le signal du démarrage arrive un peu après : on ne conclut rien avant. */
    private const val DELAI_DU_SIGNAL_MS = 5 * 60_000L

    /** L'heure à laquelle le téléphone a démarré, à la seconde près selon l'horloge. */
    fun demarrageDuTelephone(): Long = System.currentTimeMillis() - android.os.SystemClock.elapsedRealtime()

    /**
     * Vrai si le téléphone a redémarré sans que l'application en soit
     * prévenue (Xiaomi et d'autres bloquent le signal quand le démarrage
     * automatique est coupé) : Android a effacé les alarmes, et rien ne les
     * a reprogrammées. Pas si l'application a été installée ou mise à jour
     * depuis ce démarrage (elle ne pouvait pas le recevoir), ni dans les
     * premières minutes, ni sans alarme en marche. Une fois par démarrage.
     */
    fun demarrageManque(ctx: Context): Boolean {
        if (android.os.SystemClock.elapsedRealtime() < DELAI_DU_SIGNAL_MS) return false
        if (alarmes(ctx).none { it.actif }) return false
        val demarrage = demarrageDuTelephone()
        val installee = try { ctx.packageManager.getPackageInfo(ctx.packageName, 0).lastUpdateTime } catch (e: Exception) { 0L }
        if (installee > demarrage) return false
        val p = ctx.getSharedPreferences("reveil", Context.MODE_PRIVATE)
        // L'horloge peut bouger de quelques secondes entre deux calculs : une minute de marge.
        fun memeDemarrage(t: Long) = kotlin.math.abs(t - demarrage) < 60_000L
        if (memeDemarrage(p.getLong(DEMARRAGE_RECU, 0L)) || memeDemarrage(p.getLong(DEMARRAGE_SIGNALE, 0L))) return false
        p.edit().putLong(DEMARRAGE_SIGNALE, demarrage).apply()
        Log.w(Fichiers.JOURNAL, "réveil : le téléphone a redémarré sans prévenir l'application")
        return true
    }

    /** Le départ ; ou le téléphone qui redémarre, l'application mise à jour, l'heure changée. */
    class Recepteur : BroadcastReceiver() {
        override fun onReceive(ctx: Context, intention: Intent) {
            if (intention.action != ACTION) {
                toutProgrammer(ctx)
                // Les enregistrements programmés aussi (correctif 080) : Android les a oubliés de même.
                org.unicornradio.app.enregistrement.Enregistrements.toutProgrammer(ctx)
                if (intention.action == Intent.ACTION_BOOT_COMPLETED) {
                    ctx.getSharedPreferences("reveil", Context.MODE_PRIVATE).edit().putLong(DEMARRAGE_RECU, demarrageDuTelephone()).apply()
                }
                return
            }
            val id = intention.getIntExtra(ID, -1)
            val a = alarme(ctx, id) ?: return
            Log.i(Fichiers.JOURNAL, "alarme $id « ${a.nom ?: "sans nom"} » : départ")
            try {
                val heureDite = intention.getLongExtra(HEURE_DITE, 0L).takeIf { it > 0 } ?: System.currentTimeMillis()
                ContextCompat.startForegroundService(
                    ctx, Intent(ctx, ServiceLecture::class.java).setAction(ACTION).putExtra(HEURE_DITE, heureDite).putExtra(ALARME, versJson(a).toString()),
                )
            } catch (e: Exception) {
                Log.w(Fichiers.JOURNAL, "alarme $id : service impossible à lancer : ${e.message}")
            }
            when {
                // Sans nom : une fois, puis il disparaît (le service a déjà ce qu'il lui faut).
                a.nom == null -> supprimer(ctx, id)
                a.genre == Genre.COMPTE -> garder(ctx, a.copy(actif = false, fin = 0L))
                a.jours.isEmpty() -> garder(ctx, a.copy(actif = false))
                // La fois suivante, après l'heure dite (le départ a pu être deux minutes avant).
                else -> programmer(ctx, a, System.currentTimeMillis() + 2 * AVANCE_MS)
            }
            Annonces.rafraichir(ctx)
        }
    }
}
