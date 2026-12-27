package org.unicornradio.app.lecture

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.core.net.toUri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.util.UnstableApi
import java.text.Normalizer
import java.util.concurrent.ConcurrentHashMap
import org.unicornradio.app.R
import org.unicornradio.app.annuaire.Annuaire
import org.unicornradio.app.annuaire.Doublons
import org.unicornradio.app.fichier.Fichiers
import org.unicornradio.app.modele.Noeud
import org.unicornradio.app.modele.Station
import org.unicornradio.app.podcasts.Episode
import org.unicornradio.app.podcasts.Flux
import org.unicornradio.app.podcasts.Telechargements
import org.unicornradio.app.podcasts.versElement
import org.unicornradio.app.serveur.MesRadios
import org.unicornradio.app.serveur.Serveur

/**
 * Ce que montre l'écran d'une voiture, par Android Auto (correctif 077) :
 * les favoris, les dossiers et leurs sous-dossiers, les podcasts suivis et
 * leurs derniers épisodes, et la recherche, à la voix ou au clavier.
 *
 * L'écran de la voiture ne parcourt que des identifiants : chaque station y
 * porte celui de la liste d'où elle vient, pour que, choisie, elle joue avec
 * sa liste derrière elle (« suivante », « précédente » au volant). Dans le
 * lecteur, elle reprend son identifiant ordinaire, l'uuid de l'annuaire :
 * le reste de l'application ne voit pas la différence.
 *
 * Tout ici peut lire un fichier ou le réseau : appelé hors du fil principal.
 */
@UnstableApi
class Voiture(private val contexte: Context) {

    companion object {
        const val RACINE = "auto:racine"
        private const val FAVORIS = "auto:favoris"
        private const val DOSSIERS = "auto:dossiers"
        private const val DOSSIER = "auto:dossier:"
        private const val PODCASTS = "auto:podcasts"
        private const val PODCAST = "auto:podcast:"
        private const val RECHERCHE = "auto:recherche:"
        private const val STATION = "auto:st:"
        private const val EPISODE = "auto:ep:"
        private const val SEP = "\u001e"
        private const val SEP_CHEMIN = "\u001f"

        /** Les indications de présentation d'Android Auto : les dossiers en liste, les stations en grille de logos. */
        private const val STYLE_DOSSIERS = "android.media.browse.CONTENT_STYLE_BROWSABLE_HINT"
        private const val STYLE_ELEMENTS = "android.media.browse.CONTENT_STYLE_PLAYABLE_HINT"
        private const val EN_LISTE = 1
        private const val EN_GRILLE = 2
        private const val RECHERCHE_POSSIBLE = "android.media.browse.SEARCH_SUPPORTED"

        /** Les derniers épisodes d'un podcast montrés dans la voiture. */
        private const val EPISODES_MAX = 30
        private const val RESULTATS_MAX = 40
    }

    /** Les stations de chaque liste parcourue ou cherchée, et les épisodes de chaque podcast : pour jouer sans tout relire. */
    private val listes = ConcurrentHashMap<String, List<Station>>()
    private val episodes = ConcurrentHashMap<String, List<Episode>>()

    /** La liste qu'on modifie, comme l'écran principal : la copie du serveur, apparié, sinon la liste locale. */
    private fun maListe(): Noeud? =
        MesRadios(contexte, if (Serveur(contexte).apparie) MesRadios.COPIE else MesRadios.LOCALE).charger()

    fun racine(): MediaItem = dossier(
        RACINE, contexte.getString(R.string.app_name),
        Bundle().apply {
            putInt(STYLE_DOSSIERS, EN_LISTE)
            putInt(STYLE_ELEMENTS, EN_GRILLE)
            putBoolean(RECHERCHE_POSSIBLE, true)
        },
    )

    /** Les enfants d'un dossier de la voiture ; `null` pour un identifiant inconnu. */
    fun enfants(parent: String): List<MediaItem>? {
        val liste = maListe()
        return when {
            parent == RACINE -> buildList {
                add(dossier(FAVORIS, contexte.getString(R.string.mes_favoris)))
                if (liste?.sousDossiers?.isNotEmpty() == true) add(dossier(DOSSIERS, contexte.getString(R.string.auto_dossiers)))
                if (liste?.podcasts?.isNotEmpty() == true) add(dossier(PODCASTS, contexte.getString(R.string.mes_podcasts)))
            }
            parent == FAVORIS -> stations(FAVORIS, liste?.stations.orEmpty())
            parent == DOSSIERS -> liste?.sousDossiers.orEmpty().map { dossierDe(it) }
            parent.startsWith(DOSSIER) -> {
                val n = noeudDe(liste, parent) ?: return null
                n.sousDossiers.map { dossierDe(it) } + stations(parent, n.stations)
            }
            parent == PODCASTS -> liste?.podcasts.orEmpty().map { p ->
                dossier(PODCAST + p.flux, p.nom, artwork = p.image)
            }
            parent.startsWith(PODCAST) -> {
                val flux = parent.removePrefix(PODCAST)
                episodesDe(flux).map { e -> episode(e) }
            }
            else -> null
        }
    }

    /** La recherche : d'abord dans mes radios, puis dans l'annuaire, sans doublons. */
    fun chercher(requete: String): List<MediaItem> {
        val q = normaliser(requete)
        if (q.isEmpty()) return emptyList()
        val miennes = toutesMesStations().filter { normaliser(it.nom).contains(q) }
        val annuaire = try {
            Doublons.reduire(Annuaire.chercher(nom = requete)).take(RESULTATS_MAX)
        } catch (e: Exception) {
            Log.w(Fichiers.JOURNAL, "voiture : annuaire injoignable pour « $requete » : ${e.message}")
            emptyList()
        }
        val vus = HashSet<String>()
        val toutes = (miennes + annuaire).filter { vus.add(it.uuid) }.take(RESULTATS_MAX)
        val parent = RECHERCHE + requete
        return stations(parent, toutes)
    }

    /**
     * Ce que la voiture demande de jouer, rendu jouable : une station de la
     * voiture devient sa liste entière, à partir d'elle ; un épisode, les
     * épisodes de son podcast ; une demande à la voix (« joue FIP »), la
     * première station trouvée. Un élément déjà jouable (l'écran principal)
     * passe tel quel. `null` si rien ne s'y retrouve.
     */
    fun aJouer(demandes: List<MediaItem>, debut: Int): Pair<List<MediaItem>, Int>? {
        if (demandes.all { it.localConfiguration != null }) return demandes to debut
        if (demandes.size == 1) {
            val d = demandes[0]
            val requete = d.requestMetadata.searchQuery
            if (d.mediaId.isEmpty() && !requete.isNullOrBlank()) {
                val trouvee = chercher(requete).firstOrNull() ?: return null
                return aJouer(listOf(trouvee), 0)
            }
            if (d.mediaId.startsWith(STATION)) {
                val (parent, uuid) = d.mediaId.removePrefix(STATION).split(SEP, limit = 2).let { it[0] to it.getOrElse(1) { "" } }
                val liste = listes[parent] ?: stationsDe(parent)
                val i = liste.indexOfFirst { it.uuid == uuid }
                if (i < 0) return null
                return liste.map { it.versElement() } to i
            }
            if (d.mediaId.startsWith(EPISODE)) {
                val (flux, guid) = d.mediaId.removePrefix(EPISODE).split(SEP, limit = 2).let { it[0] to it.getOrElse(1) { "" } }
                val liste = episodes[flux] ?: episodesDe(flux)
                val i = liste.indexOfFirst { it.guid == guid }
                if (i < 0) return null
                val tele = Telechargements(contexte)
                return liste.map { e -> tele.fichierDe(e)?.let { e.versElement(it.toUri().toString()) } ?: e.versElement() } to i
            }
        }
        // Plusieurs éléments sans adresse : chacun résolu seul, les introuvables laissés de côté.
        val resolus = demandes.mapNotNull { d -> if (d.localConfiguration != null) d else aJouer(listOf(d), 0)?.let { (l, i) -> l[i] } }
        return if (resolus.isEmpty()) null else resolus to debut.coerceIn(0, resolus.size - 1)
    }

    // ---- Les éléments ----

    private fun dossier(id: String, titre: String, extras: Bundle? = null, artwork: String? = null) = MediaItem.Builder()
        .setMediaId(id)
        .setMediaMetadata(
            MediaMetadata.Builder()
                .setTitle(titre)
                .setIsBrowsable(true)
                .setIsPlayable(false)
                .setMediaType(MediaMetadata.MEDIA_TYPE_FOLDER_RADIO_STATIONS)
                .apply { artwork?.let { setArtworkUri(it.toUri()) } }
                .apply { extras?.let { setExtras(it) } }
                .build(),
        )
        .build()

    private fun dossierDe(n: Noeud) = dossier(DOSSIER + n.chemin.orEmpty().joinToString(SEP_CHEMIN), n.titre)

    private fun stations(parent: String, liste: List<Station>): List<MediaItem> {
        listes[parent] = liste
        return liste.map { s ->
            MediaItem.Builder()
                .setMediaId(STATION + parent + SEP + s.uuid)
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(s.nom)
                        .setSubtitle(listOfNotNull(s.pays, s.pastille.takeIf { it.isNotEmpty() }).joinToString(" · ").ifEmpty { null })
                        .setStation(s.nom)
                        .setArtworkUri(s.logo?.toUri())
                        .setIsBrowsable(false)
                        .setIsPlayable(true)
                        .setMediaType(MediaMetadata.MEDIA_TYPE_RADIO_STATION)
                        .build(),
                )
                .build()
        }
    }

    private fun episode(e: Episode) = MediaItem.Builder()
        .setMediaId(EPISODE + e.flux + SEP + e.guid)
        .setMediaMetadata(
            MediaMetadata.Builder()
                .setTitle(e.titre)
                .setSubtitle(e.podcast)
                .setArtworkUri(e.vignette?.toUri())
                .setIsBrowsable(false)
                .setIsPlayable(true)
                .setMediaType(MediaMetadata.MEDIA_TYPE_PODCAST_EPISODE)
                .build(),
        )
        .build()

    // ---- Les listes ----

    private fun noeudDe(liste: Noeud?, id: String): Noeud? {
        val chemin = id.removePrefix(DOSSIER).split(SEP_CHEMIN)
        return liste?.tousLesDossiers()?.firstOrNull { it.chemin == chemin }
    }

    /** Une liste relue, si la voiture rejoue une station sans l'avoir parcourue dans cette session. */
    private fun stationsDe(parent: String): List<Station> {
        val liste = maListe()
        return when {
            parent == FAVORIS -> liste?.stations.orEmpty()
            parent.startsWith(DOSSIER) -> noeudDe(liste, parent)?.stations.orEmpty()
            parent.startsWith(RECHERCHE) -> { chercher(parent.removePrefix(RECHERCHE)); listes[parent].orEmpty() }
            else -> emptyList()
        }
    }

    private fun episodesDe(flux: String): List<Episode> {
        val podcast = maListe()?.podcasts?.firstOrNull { it.flux == flux }
        val lus = try {
            Flux.lire(flux, podcast).episodes.take(EPISODES_MAX)
        } catch (e: Exception) {
            Log.w(Fichiers.JOURNAL, "voiture : flux illisible $flux : ${e.message}")
            emptyList()
        }
        episodes[flux] = lus
        return lus
    }

    private fun toutesMesStations(): List<Station> {
        val liste = maListe() ?: return emptyList()
        return liste.stations + liste.tousLesDossiers().flatMap { it.stations }
    }

    private fun normaliser(t: String): String =
        Normalizer.normalize(t, Normalizer.Form.NFD).replace(Regex("\\p{M}+"), "").lowercase().trim()
}
