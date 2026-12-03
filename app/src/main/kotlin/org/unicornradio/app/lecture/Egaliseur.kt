package org.unicornradio.app.lecture

import android.content.Context
import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.BaseAudioProcessor
import androidx.media3.common.util.UnstableApi
import org.json.JSONArray
import org.json.JSONObject
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tanh

/**
 * L'égaliseur : dix bandes, de 31 Hz à 16 kHz, de −12 à +12 dB, un gain
 * de −12 à +12 dB sur l'ensemble, des préréglages et les siens sous un nom.
 * Le son est traité dans le lecteur de l'application (`Processeur`, posé
 * dans la chaîne audio de Media3 par le service), pas par l'égaliseur
 * d'Android, dont le nombre de bandes change d'un téléphone à l'autre.
 *
 * Un réglage général, et, pour les stations qu'on veut, un réglage à elles
 * (« Pour cette station ») : il s'applique dès qu'elle joue, le général
 * ailleurs. Ce qu'on règle va au réglage de la station qui joue si elle en
 * a un, au général sinon. Les épisodes prennent le général.
 *
 * Le service et l'écran vivent dans le même processus : ce qu'on règle
 * ici est lu par le fil audio à la mémoire tampon suivante.
 */
object Egaliseur {

    /** Les fréquences centrales, en Hz. */
    val FREQUENCES = intArrayOf(31, 62, 125, 250, 500, 1_000, 2_000, 4_000, 8_000, 16_000)
    const val MAX_DB = 12
    /** Le gain sur l'ensemble, de −12 à +12 dB. */
    const val MAX_GAIN = 12

    /** Un préréglage : le nom (une clef pour ceux de l'application, le nom tapé pour les siens) et les gains. */
    class Prereglage(val nom: String, val gains: IntArray, val aSoi: Boolean)

    /** Ceux de l'application ; « perso » est le dernier réglage à la main. */
    val PREREGLAGES = listOf(
        Prereglage("plat", intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0), false),
        Prereglage("rock", intArrayOf(5, 4, 3, 1, -1, -1, 1, 3, 4, 5), false),
        Prereglage("pop", intArrayOf(-1, 1, 3, 4, 3, 1, -1, -1, 1, 2), false),
        Prereglage("jazz", intArrayOf(3, 2, 1, 2, -1, -1, 0, 1, 2, 3), false),
        Prereglage("classique", intArrayOf(4, 3, 2, 1, -1, -1, 0, 2, 3, 4), false),
        Prereglage("basses", intArrayOf(7, 6, 5, 3, 1, 0, 0, 0, 0, 0), false),
        Prereglage("voix", intArrayOf(-3, -2, -1, 1, 3, 4, 4, 3, 1, -1), false),
    )
    const val PERSO = "perso"

    /** Un réglage complet : celui de tout le monde, ou celui d'une station. */
    private class Reglage(val actif: Boolean, val gains: IntArray, val choisi: String, val gain: Int)

    @Volatile var actif = false
        private set
    @Volatile var gains = IntArray(FREQUENCES.size)
        private set
    /** Le préréglage choisi : une clef de `PREREGLAGES`, `PERSO`, ou le nom d'un des siens. */
    @Volatile var choisi = "plat"
        private set
    /** Le gain sur l'ensemble, en dB. */
    @Volatile var gain = 0
        private set
    /** Monte à chaque changement : le fil audio recalcule ses filtres. */
    @Volatile var version = 0
        private set

    /** La station qui joue (son identifiant, son nom), `null` pour un épisode ou rien. */
    @Volatile var station: String? = null
        private set
    @Volatile var nomStation: String? = null
        private set
    /** Vrai quand la station qui joue a son propre réglage : c'est lui qu'on voit et qu'on règle. */
    @Volatile var pourLaStation = false
        private set

    /** Les réglages des stations, par identifiant. */
    private var parStation = HashMap<String, Reglage>()

    private var charge = false

    private fun prefs(ctx: Context) = ctx.applicationContext.getSharedPreferences("egaliseur", Context.MODE_PRIVATE)

    @Synchronized
    fun charger(ctx: Context) {
        if (charge) return
        parStation = lireLesStations(prefs(ctx).getString("stations", null))
        charge = true
        appliquer(ctx)
    }

    /** Le réglage de la station qui joue, s'il y en a un, sinon le général, devient celui qu'on entend. */
    private fun appliquer(ctx: Context) {
        val r = station?.let { parStation[it] } ?: general(ctx)
        pourLaStation = station?.let { parStation.containsKey(it) } == true
        actif = r.actif
        gains = r.gains.copyOf()
        choisi = r.choisi
        gain = r.gain
        version++
    }

    private fun general(ctx: Context): Reglage {
        val p = prefs(ctx)
        return Reglage(
            p.getBoolean("actif", false),
            lireGains(p.getString("gains", null)) ?: IntArray(FREQUENCES.size),
            p.getString("choisi", "plat") ?: "plat",
            p.getInt("gain", 0).coerceIn(-MAX_GAIN, MAX_GAIN),
        )
    }

    /** Le service, à chaque station ou épisode qui commence : `null` hors d'une station. */
    @Synchronized
    fun surLaStation(ctx: Context, uuid: String?, nom: String?) {
        if (!charge) charger(ctx)
        if (uuid == station) return
        station = uuid
        nomStation = nom
        appliquer(ctx)
    }

    private fun lireGains(texte: String?): IntArray? {
        val morceaux = texte?.split(',')?.mapNotNull { it.trim().toIntOrNull() } ?: return null
        if (morceaux.size != FREQUENCES.size) return null
        return morceaux.map { it.coerceIn(-MAX_DB, MAX_DB) }.toIntArray()
    }

    private fun lireLesStations(texte: String?): HashMap<String, Reglage> {
        val o = try { JSONObject(texte ?: "{}") } catch (e: Exception) { JSONObject() }
        val lus = HashMap<String, Reglage>()
        for (uuid in o.keys()) {
            val r = o.optJSONObject(uuid) ?: continue
            val g = lireGains(r.optString("gains")) ?: continue
            lus[uuid] = Reglage(r.optBoolean("actif", true), g, r.optString("choisi", PERSO), r.optInt("gain", 0).coerceIn(-MAX_GAIN, MAX_GAIN))
        }
        return lus
    }

    private fun ecrireLesStations(ctx: Context) {
        val o = JSONObject()
        for ((uuid, r) in parStation) {
            o.put(uuid, JSONObject().put("actif", r.actif).put("gains", r.gains.joinToString(",")).put("choisi", r.choisi).put("gain", r.gain))
        }
        prefs(ctx).edit().putString("stations", o.toString()).apply()
    }

    /** Ce qu'on entend est gardé là où il vit : le réglage de la station qui joue, ou le général. */
    private fun enregistrer(ctx: Context) {
        val uuid = station
        if (pourLaStation && uuid != null) {
            parStation[uuid] = Reglage(actif, gains.copyOf(), choisi, gain)
            ecrireLesStations(ctx)
        } else {
            prefs(ctx).edit()
                .putBoolean("actif", actif)
                .putString("gains", gains.joinToString(","))
                .putString("choisi", choisi)
                .putInt("gain", gain)
                .apply()
        }
        version++
    }

    @Synchronized
    fun activer(ctx: Context, oui: Boolean) {
        actif = oui
        enregistrer(ctx)
    }

    /** Une bande bougée à la main : le réglage devient « perso », gardé comme tel. */
    @Synchronized
    fun regler(ctx: Context, bande: Int, db: Int) {
        val g = gains.copyOf()
        g[bande] = db.coerceIn(-MAX_DB, MAX_DB)
        gains = g
        choisi = PERSO
        prefs(ctx).edit().putString("perso", g.joinToString(",")).apply()
        enregistrer(ctx)
    }

    /** Le gain sur l'ensemble : pour une station enregistrée trop bas ou trop fort. */
    @Synchronized
    fun reglerLeGain(ctx: Context, db: Int) {
        gain = db.coerceIn(-MAX_GAIN, MAX_GAIN)
        enregistrer(ctx)
    }

    @Synchronized
    fun choisir(ctx: Context, p: Prereglage) {
        gains = p.gains.copyOf()
        choisi = p.nom
        enregistrer(ctx)
    }

    /**
     * « Pour cette station » : coché, le réglage qu'on entend devient celui
     * de la station qui joue ; décoché, elle l'oublie et reprend le général.
     */
    @Synchronized
    fun pourCetteStation(ctx: Context, oui: Boolean) {
        val uuid = station ?: return
        if (oui) {
            parStation[uuid] = Reglage(actif, gains.copyOf(), choisi, gain)
        } else {
            parStation.remove(uuid)
        }
        ecrireLesStations(ctx)
        appliquer(ctx)
    }

    /** « Perso » : le dernier réglage fait à la main, plat s'il n'y en a pas. */
    fun perso(ctx: Context): Prereglage =
        Prereglage(PERSO, lireGains(prefs(ctx).getString("perso", null)) ?: IntArray(FREQUENCES.size), false)

    /** Les siens, dans l'ordre où ils ont été enregistrés. */
    fun lesSiens(ctx: Context): List<Prereglage> {
        val a = try { JSONArray(prefs(ctx).getString("siens", "[]")) } catch (e: Exception) { JSONArray() }
        return (0 until a.length()).mapNotNull { i ->
            val o = a.optJSONObject(i) ?: return@mapNotNull null
            val g = lireGains(o.optString("gains")) ?: return@mapNotNull null
            Prereglage(o.optString("nom").ifBlank { return@mapNotNull null }, g, true)
        }
    }

    /** Enregistrer le réglage actuel sous un nom ; le même nom remplace. */
    @Synchronized
    fun enregistrerSous(ctx: Context, nom: String) {
        val siens = lesSiens(ctx).filter { it.nom != nom } + Prereglage(nom, gains.copyOf(), true)
        ecrireLesSiens(ctx, siens)
        choisi = nom
        enregistrer(ctx)
    }

    @Synchronized
    fun supprimer(ctx: Context, nom: String) {
        ecrireLesSiens(ctx, lesSiens(ctx).filter { it.nom != nom })
        if (choisi == nom) { choisi = PERSO; prefs(ctx).edit().putString("perso", gains.joinToString(",")).apply(); enregistrer(ctx) }
    }

    private fun ecrireLesSiens(ctx: Context, siens: List<Prereglage>) {
        val a = JSONArray()
        siens.forEach { a.put(JSONObject().put("nom", it.nom).put("gains", it.gains.joinToString(","))) }
        prefs(ctx).edit().putString("siens", a.toString()).apply()
    }

    // ---- Le fichier d'échange ----

    /**
     * La clef `egaliseurs` de la section : le réglage de chacune de ces
     * stations qui en a un, allumé. Les fréquences vont avec les gains : un
     * lecteur qui a d'autres bandes s'y retrouve.
     */
    @Synchronized
    fun pourLExport(ctx: Context, uuids: Set<String>): JSONArray {
        if (!charge) charger(ctx)
        val a = JSONArray()
        for ((uuid, r) in parStation) {
            if (uuid !in uuids || !r.actif) continue
            a.put(
                JSONObject()
                    .put("station_uuid", uuid)
                    .put("frequences", JSONArray(FREQUENCES.toList()))
                    .put("gains", JSONArray(r.gains.toList()))
                    .put("gain", r.gain),
            )
        }
        return a
    }

    /**
     * Les réglages d'un fichier importé : comme pour le reste, rien n'est
     * effacé, une station qui a déjà le sien le garde. Rend le nombre de
     * réglages ajoutés.
     */
    @Synchronized
    fun importer(ctx: Context, tableau: JSONArray?): Int {
        if (tableau == null || tableau.length() == 0) return 0
        if (!charge) charger(ctx)
        var ajoutes = 0
        for (i in 0 until tableau.length()) {
            val o = tableau.optJSONObject(i) ?: continue
            val uuid = o.optString("station_uuid").ifBlank { null } ?: continue
            if (parStation.containsKey(uuid)) continue
            val g = o.optJSONArray("gains") ?: continue
            val f = o.optJSONArray("frequences")
            val lus = (0 until g.length()).map { g.optDouble(it, 0.0) }
            val freqs = if (f != null && f.length() == lus.size) (0 until f.length()).map { f.optDouble(it, 0.0) }
            else if (lus.size == FREQUENCES.size) FREQUENCES.map { it.toDouble() }
            else continue
            if (lus.isEmpty() || freqs.any { it <= 0.0 }) continue
            val gains = reechantillonner(lus, freqs).map { it.roundToInt().coerceIn(-MAX_DB, MAX_DB) }.toIntArray()
            val gain = o.optDouble("gain", 0.0).roundToInt().coerceIn(-MAX_GAIN, MAX_GAIN)
            parStation[uuid] = Reglage(true, gains, PERSO, gain)
            ajoutes++
        }
        if (ajoutes > 0) {
            ecrireLesStations(ctx)
            appliquer(ctx)
        }
        return ajoutes
    }

    /**
     * Des gains donnés sur d'autres fréquences, lus sur les nôtres : droite
     * entre deux points voisins, sur l'échelle logarithmique des fréquences ;
     * au-delà des bords, la valeur du bord.
     */
    private fun reechantillonner(gains: List<Double>, freqs: List<Double>): List<Double> {
        val points = freqs.zip(gains).sortedBy { it.first }
        return FREQUENCES.map { cible ->
            val x = ln(cible.toDouble())
            if (x <= ln(points.first().first)) return@map points.first().second
            if (x >= ln(points.last().first)) return@map points.last().second
            val j = points.indexOfFirst { ln(it.first) >= x }
            val (f0, g0) = points[j - 1]
            val (f1, g1) = points[j]
            val a = ln(f0); val b = ln(f1)
            if (b == a) g1 else g0 + (g1 - g0) * (x - a) / (b - a)
        }
    }

    // ---- Le calcul ----

    /** La largeur des bandes : une octave chacune, qui se recouvrent juste assez. */
    private const val Q = 1.41

    /**
     * Les coefficients d'un filtre en cloche (« peaking »), normalisés :
     * b0, b1, b2, a1, a2. Formules classiques du « cookbook » de R. Bristow-Johnson.
     */
    fun coefficients(frequence: Double, db: Double, tauxHz: Int): DoubleArray {
        val a = 10.0.pow(db / 40.0)
        val w0 = 2 * PI * frequence / tauxHz
        val alpha = sin(w0) / (2 * Q)
        val cw = cos(w0)
        val a0 = 1 + alpha / a
        return doubleArrayOf(
            (1 + alpha * a) / a0,
            (-2 * cw) / a0,
            (1 - alpha * a) / a0,
            (-2 * cw) / a0,
            (1 - alpha / a) / a0,
        )
    }

    /** La réponse de l'ensemble, en dB, à une fréquence : pour dessiner la courbe. */
    fun reponse(gains: IntArray, frequence: Double, tauxHz: Int = 48_000): Double {
        val w = 2 * PI * frequence / tauxHz
        var total = 0.0
        for (i in FREQUENCES.indices) {
            if (gains[i] == 0 || FREQUENCES[i] >= tauxHz / 2) continue
            val c = coefficients(FREQUENCES[i].toDouble(), gains[i].toDouble(), tauxHz)
            // |H(e^jw)|² d'un biquad.
            val cr = cos(w); val sr = sin(w); val c2 = cos(2 * w); val s2 = sin(2 * w)
            val nr = c[0] + c[1] * cr + c[2] * c2; val ni = -(c[1] * sr + c[2] * s2)
            val dr = 1 + c[3] * cr + c[4] * c2; val di = -(c[3] * sr + c[4] * s2)
            total += 10 * kotlin.math.log10((nr * nr + ni * ni) / (dr * dr + di * di))
        }
        return total
    }

    /**
     * Dans la chaîne audio du lecteur : du PCM 16 bits, filtré bande par
     * bande, canal par canal. Coupé, il recopie tel quel. Un gain d'entrée
     * baisse le tout d'autant que la bande la plus poussée, pour ne pas
     * saturer, puis applique le gain sur l'ensemble. Le gain poussé, ce qui
     * dépasserait est arrondi en douceur près du plafond plutôt qu'écrêté
     * net : une station déjà forte ne grésille pas. Sinon, écrêté.
     */
    @UnstableApi
    class Processeur : BaseAudioProcessor() {
        private var vue = -1
        private var filtres: Array<DoubleArray> = emptyArray()
        private var preampli = 1.0
        /** Un gain poussé : les crêtes s'arrondissent près du plafond ; sinon, rien ne change au son. */
        private var arrondir = false
        private var enService = false
        /** L'état des filtres : par canal, par bande, x1 x2 y1 y2. */
        private var etat = Array(0) { DoubleArray(0) }

        override fun onConfigure(entree: AudioProcessor.AudioFormat): AudioProcessor.AudioFormat {
            // Autre chose que du 16 bits (rare : la sortie en flottants est coupée) : on se met de côté.
            if (entree.encoding != C.ENCODING_PCM_16BIT) return AudioProcessor.AudioFormat.NOT_SET
            etat = Array(entree.channelCount * FREQUENCES.size) { DoubleArray(4) }
            vue = -1
            return entree
        }

        private fun preparer() {
            if (vue == version) return
            vue = version
            val taux = inputAudioFormat.sampleRate
            val g = gains
            enService = actif && (g.any { it != 0 } || gain != 0)
            filtres = Array(FREQUENCES.size) { i ->
                if (g[i] == 0 || FREQUENCES[i] >= taux / 2) doubleArrayOf(1.0, 0.0, 0.0, 0.0, 0.0)
                else coefficients(FREQUENCES[i].toDouble(), g[i].toDouble(), taux)
            }
            preampli = 10.0.pow((gain - max(0, g.maxOrNull() ?: 0)) / 20.0)
            arrondir = gain > 0
        }

        override fun queueInput(entree: ByteBuffer) {
            val reste = entree.remaining()
            if (reste == 0) return
            preparer()
            val sortie = replaceOutputBuffer(reste)
            if (!enService) {
                sortie.put(entree)
                sortie.flip()
                return
            }
            val canaux = inputAudioFormat.channelCount
            val source = entree.order(ByteOrder.nativeOrder())
            var canal = 0
            val nb = FREQUENCES.size
            while (source.remaining() >= 2) {
                var x = source.short.toDouble() * preampli
                val base = canal * nb
                for (b in 0 until nb) {
                    val c = filtres[b]
                    if (c[1] == 0.0 && c[0] == 1.0) continue
                    val s = etat[base + b]
                    val y = c[0] * x + c[1] * s[0] + c[2] * s[1] - c[3] * s[2] - c[4] * s[3]
                    s[1] = s[0]; s[0] = x; s[3] = s[2]; s[2] = y
                    x = y
                }
                val v = (if (arrondir) adoucir(x) else x).coerceIn(-32768.0, 32767.0).toInt().toShort()
                sortie.putShort(v)
                canal = if (canal + 1 == canaux) 0 else canal + 1
            }
            sortie.flip()
        }

        override fun onFlush(metadonnees: AudioProcessor.StreamMetadata) {
            for (s in etat) s.fill(0.0)
        }

        @Deprecated("Media3 appelle l'une ou l'autre selon sa version")
        override fun onFlush() {
            for (s in etat) s.fill(0.0)
        }

        override fun onReset() {
            etat = Array(0) { DoubleArray(0) }
            vue = -1
        }
    }

    /** Le seuil d'où l'on arrondit, aux trois quarts du plafond. */
    private const val SEUIL = 0.75 * 32767.0

    /** Sous le seuil, tel quel ; au-dessus, une courbe qui tend vers le plafond sans jamais le passer. */
    private fun adoucir(x: Double): Double {
        val a = abs(x)
        if (a <= SEUIL) return x
        val marge = 32767.0 - SEUIL
        val y = SEUIL + marge * tanh((a - SEUIL) / marge)
        return if (x < 0) -y else y
    }

    /** « +3 », « 0 », « −2 » : la valeur d'une bande. */
    fun libelle(db: Int): String = if (db > 0) "+$db" else "$db"
}
