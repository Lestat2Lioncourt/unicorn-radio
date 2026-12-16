package org.unicornradio.app.annuaire

import org.unicornradio.app.modele.Station
import java.net.URI
import java.text.Normalizer

/**
 * Les doublons d'un résultat de recherche : une même station paraît souvent
 * plusieurs fois dans l'annuaire, une fiche par format ou par débit. La
 * règle du bureau, sans ses pastilles : **c'est l'adresse qui dit la
 * vérité, pas le nom**. Groupées d'abord par souche d'adresse (hôte et
 * chemin sans codec ni débit), puis les groupes dont la principale, la plus
 * votée, porte le même nom nettoyé, dans le même pays, sont réunis : par la
 * principale seulement, une fiche mal nommée réunirait sinon toute une
 * famille. Il reste une ligne par groupe : **la meilleure qualité**, le plus
 * fort débit, puis les votes. Les groupes gardent leur rang, celui de leur
 * fiche la plus votée.
 */
object Doublons {

    private val CROCHETS = Regex(
        "[\\[(][^\\])]*(aac|mp3|ogg|opus|kbps|\\d{2,3}\\s?k\\b|hifi|lofi|midfi|low|high|hd|bitrate|metadata|pub)[^\\])]*[\\])]",
        RegexOption.IGNORE_CASE,
    )
    private val SUFFIXE = Regex("[-–|]\\s*(aac|mp3|ogg)\\s*\\d*\\s*\\w*$", RegexOption.IGNORE_CASE)
    private val ACCENTS = Regex("\\p{Mn}+")
    private val AUTRE = Regex("[^a-z0-9]+")

    private val EXTENSION = Regex("\\.(mp3|aac|aacp|ogg|opus|m3u8?|pls|flac)$", RegexOption.IGNORE_CASE)
    private val QUALITE = Regex("[-_.](high|low|hifi|lofi|midfi|hd|sd)$", RegexOption.IGNORE_CASE)
    private val DEBIT = Regex("[-_.](32|40|48|56|64|80|96|112|128|160|192|256|320)k?(bps)?$", RegexOption.IGNORE_CASE)

    fun clefDeNom(nom: String): String {
        val sans = SUFFIXE.replace(CROCHETS.replace(nom, " "), " ")
        return AUTRE.replace(ACCENTS.replace(Normalizer.normalize(sans, Normalizer.Form.NFD), "").lowercase(), " ").trim()
    }

    fun clefDeFlux(url: String): String = try {
        val u = URI(url)
        var chemin = (u.rawPath ?: "").lowercase()
        chemin = EXTENSION.replace(chemin, "")
        chemin = QUALITE.replace(chemin, "")
        chemin = DEBIT.replace(chemin, "")
        (u.host ?: "").lowercase() + chemin.trimEnd('/')
    } catch (e: Exception) {
        url
    }

    private val parVotes = compareByDescending<Station> { it.votes ?: 0 }.thenByDescending { it.debit ?: 0 }
    private val parQualite = compareByDescending<Station> { it.debit ?: 0 }.thenByDescending { it.votes ?: 0 }

    /** Une station par groupe, la meilleure qualité, au rang du groupe. */
    fun reduire(stations: List<Station>): List<Station> {
        if (stations.size < 2) return stations
        val parFlux = LinkedHashMap<String, MutableList<Station>>()
        for (s in stations) parFlux.getOrPut(clefDeFlux(s.url)) { ArrayList() } += s
        val parNom = LinkedHashMap<String, MutableList<Station>>()
        for (g in parFlux.values) {
            val principale = g.sortedWith(parVotes).first()
            parNom.getOrPut((principale.paysCode ?: "") + "|" + clefDeNom(principale.nom)) { ArrayList() } += g
        }
        return parNom.values
            .sortedWith(compareByDescending { g -> g.maxOf { it.votes ?: 0 } })
            .map { g ->
                val meilleure = g.sortedWith(parQualite).first()
                // Le logo d'une autre fiche du groupe quand la meilleure n'en a pas.
                if (meilleure.logo.isNullOrBlank()) meilleure.copy(logo = g.firstNotNullOfOrNull { it.logo?.takeIf(String::isNotBlank) })
                else meilleure
            }
    }
}
