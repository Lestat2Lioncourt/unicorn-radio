package org.unicornradio.app.lecture

import androidx.media3.cast.CastPlayer
import androidx.media3.cast.DefaultMediaItemConverter
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.cast.MediaItemConverter
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.util.UnstableApi
import com.google.android.gms.cast.MediaQueueItem
import android.os.SystemClock
import android.util.Log
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.ConcurrentHashMap
import org.unicornradio.app.BuildConfig
import org.unicornradio.app.fichier.Fichiers
import org.unicornradio.app.podcasts.estUnEpisode

/**
 * Ce qui part vers une enceinte ou une TV Cast (correctif 076). Le
 * récepteur par défaut de Google reçoit l'adresse du flux et va le chercher
 * lui-même : le téléphone n'est plus qu'une télécommande.
 *
 * Trois retouches avant le convertisseur de Media3 : un type de contenu
 * toujours donné (le récepteur le demande, nos stations n'en portent que
 * pour le HLS), le nom de la station pour titre plutôt que le dernier titre
 * ICY reçu, et pas de pochette locale, que le récepteur ne saurait pas lire.
 * Au retour, l'élément d'origine est rendu tel quel, ses extras compris
 * (pays, épisode), que le convertisseur ne transporte pas.
 */
@UnstableApi
object VersLeCast : MediaItemConverter {

    private val base = DefaultMediaItemConverter()
    private val origines = ConcurrentHashMap<String, MediaItem>()

    override fun toMediaQueueItem(mediaItem: MediaItem): MediaQueueItem {
        origines[mediaItem.mediaId] = mediaItem
        val conf = mediaItem.localConfiguration
        val fiche = mediaItem.mediaMetadata
        val ficheCast = fiche.buildUpon().apply {
            if (!mediaItem.estUnEpisode) fiche.station?.let { setTitle(it) }
            if (fiche.artworkUri?.scheme?.startsWith("http") != true) setArtworkUri(null)
        }.build()
        val envoye = mediaItem.buildUpon()
            .setMediaMetadata(ficheCast)
            .apply { if (conf != null && conf.mimeType == null) setMimeType(typeDe(conf.uri.toString())) }
            .apply { conf?.let { Adresses.connue(it.uri.toString()) }?.let { setUri(it) } }
            .build()
        return base.toMediaQueueItem(envoye)
    }

    override fun toMediaItem(mediaQueueItem: MediaQueueItem): MediaItem {
        val recu = base.toMediaItem(mediaQueueItem)
        return origines[recu.mediaId] ?: recu
    }

    /** Le type d'après l'adresse ; le MP3 par défaut, que le récepteur corrige de lui-même au besoin. */
    private fun typeDe(url: String): String {
        val chemin = url.substringBefore('?').lowercase()
        return when {
            chemin.endsWith(".m3u8") -> MimeTypes.APPLICATION_M3U8
            chemin.endsWith(".aac") || chemin.endsWith(".aacp") -> MimeTypes.AUDIO_AAC
            chemin.endsWith(".ogg") || chemin.endsWith(".oga") -> MimeTypes.AUDIO_OGG
            chemin.endsWith(".opus") -> MimeTypes.AUDIO_OPUS
            chemin.endsWith(".m4a") || chemin.endsWith(".mp4") -> MimeTypes.AUDIO_MP4
            chemin.endsWith(".flac") -> MimeTypes.AUDIO_FLAC
            else -> MimeTypes.AUDIO_MPEG
        }
    }
}

/**
 * L'adresse au bout des redirections, que l'enceinte reçoit à la place de
 * celle de la station. Le téléphone suit les détours sans peine ; le
 * récepteur, une page https, ne passe pas un détour qui revient au http
 * (« Britpop » de laut.fm : http, puis la page https du site, puis le flux en
 * http ; le chargement échouait sans un mot, essai du 2026-12-27). Retenue
 * dix minutes : une adresse finale porte parfois un jeton daté.
 */
object Adresses {
    private class Connue(val finale: String, val le: Long)

    private val connues = ConcurrentHashMap<String, Connue>()
    private const val GARDE_MS = 10 * 60_000L
    private const val DETOURS = 6

    /** L'adresse finale déjà trouvée, sans réseau : pour le convertisseur, sur le fil principal. */
    fun connue(url: String): String? =
        connues[url]?.takeIf { SystemClock.elapsedRealtime() - it.le < GARDE_MS }?.finale

    /** Suit les redirections, sur un fil à part (réseau). En cas d'échec, l'adresse d'origine. */
    fun suivre(url: String): String {
        if (!url.startsWith("http")) return url
        connue(url)?.let { return it }
        var ici = url
        try {
            for (i in 0 until DETOURS) {
                val c = (URL(ici).openConnection() as HttpURLConnection).apply {
                    instanceFollowRedirects = false
                    connectTimeout = 4_000
                    readTimeout = 4_000
                    setRequestProperty("User-Agent", "Unicorn-Radio/${BuildConfig.VERSION_NAME}")
                }
                try {
                    val vers = c.getHeaderField("Location")
                    if (c.responseCode !in 300..399 || vers == null) break
                    ici = URL(URL(ici), vers).toString()
                } finally {
                    c.disconnect()
                }
            }
        } catch (e: Exception) {
            Log.w(Fichiers.JOURNAL, "cast : redirections de $url non suivies : ${e.message}")
            return url
        }
        connues[url] = Connue(ici, SystemClock.elapsedRealtime())
        if (ici != url) Log.i(Fichiers.JOURNAL, "cast : $url mène à $ici")
        return ici
    }
}

/**
 * Le passage d'un lecteur à l'autre, téléphone vers enceinte ou retour. Celui
 * de Media3 recopie la position : pour un direct, l'enceinte attendait une
 * minute du flux qui n'existe pas, et restait au sablier (essai du
 * 2026-12-26 ; une pause puis lecture la débloquait). Ici, une station part
 * sur le direct, un épisode à sa position ; la file suit, sans ce que
 * l'enceinte ne peut pas lire (un fichier téléchargé), et la lecture est
 * relancée si elle jouait.
 *
 * Le retour sur le téléphone se fait en pause. L'application ne distingue
 * pas un cast arrêté d'un wifi tombé : dans les deux cas l'enceinte
 * disparaît. Wifi coupé, le téléphone repartait sur les données mobiles
 * pendant que l'enceinte jouait toujours, le son en double (essai du
 * 2026-12-26). En pause, rien ne part seul ; un appui sur lecture relance.
 */
@UnstableApi
object Passage : CastPlayer.TransferCallback {
    override fun transferState(source: Player, target: Player) {
        val versEnceinte = target.deviceInfo.playbackType == androidx.media3.common.DeviceInfo.PLAYBACK_TYPE_REMOTE
        val tous = (0 until source.mediaItemCount).map { source.getMediaItemAt(it) }
        val ici = source.currentMediaItemIndex
        val gardes = tous.withIndex().filter { (_, m) -> !versEnceinte || m.localConfiguration?.uri?.scheme?.startsWith("http") == true }
        if (gardes.isEmpty()) {
            target.stop()
            target.clearMediaItems()
            return
        }
        val index = gardes.indexOfFirst { it.index >= ici }.let { if (it < 0) gardes.size - 1 else it }
        val courant = gardes[index].value
        val position = if (courant.estUnEpisode && gardes[index].index == ici) source.currentPosition else C.TIME_UNSET
        val jouait = source.playWhenReady
        target.setMediaItems(gardes.map { it.value }, index, position)
        target.repeatMode = source.repeatMode
        target.prepare()
        target.playWhenReady = jouait && versEnceinte
    }
}
