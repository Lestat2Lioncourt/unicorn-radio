package org.unicornradio.app.lecture

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri

/**
 * Chercher un titre aimé dans une application de musique : l'écran de
 * recherche, le texte déjà tapé, sans lancer la lecture (la radio continue).
 * Seules les applications installées sont proposées ; « Sur le web » toujours.
 * Une application qui ne comprend pas son lien : sa recherche s'ouvre dans le
 * navigateur, sur le site du service.
 */
object Musique {

    /** `appli` : le lien donné à l'application ; `web` : le même sur le site, pour le navigateur. */
    class Service(val id: String, val nom: String, val paquet: String?, val appli: (String) -> String, val web: (String) -> String)

    const val WEB = "web"

    /** Par ordre alphabétique, sans favori ; « Sur le web » à part, en dernier. */
    val SERVICES = listOf(
        Service("amazon", "Amazon Music", "com.amazon.mp3",
            { "https://music.amazon.com/search/$it" }, { "https://music.amazon.com/search/$it" }),
        Service("apple", "Apple Music", "com.apple.android.music",
            { "https://music.apple.com/search?term=$it" }, { "https://music.apple.com/search?term=$it" }),
        Service("deezer", "Deezer", "deezer.android.app",
            { "deezer://www.deezer.com/search/$it" }, { "https://www.deezer.com/search/$it" }),
        Service("qobuz", "Qobuz", "com.qobuz.music",
            { "https://play.qobuz.com/search?q=$it" }, { "https://play.qobuz.com/search?q=$it" }),
        Service("soundcloud", "SoundCloud", "com.soundcloud.android",
            { "https://soundcloud.com/search?q=$it" }, { "https://soundcloud.com/search?q=$it" }),
        Service("spotify", "Spotify", "com.spotify.music",
            { "spotify:search:$it" }, { "https://open.spotify.com/search/$it" }),
        Service("tidal", "Tidal", "com.aspiro.tidal",
            { "https://listen.tidal.com/search?q=$it" }, { "https://listen.tidal.com/search?q=$it" }),
        Service("youtubemusic", "YouTube Music", "com.google.android.apps.youtube.music",
            { "https://music.youtube.com/search?q=$it" }, { "https://music.youtube.com/search?q=$it" }),
    )

    private fun prefs(ctx: Context) = ctx.getSharedPreferences("musique", Context.MODE_PRIVATE)

    /** Les applications installées, la dernière utilisée en tête ; `null` dans la liste : « Sur le web », en dernier. */
    fun proposees(ctx: Context): List<Service?> {
        val pm = ctx.packageManager
        val installees = SERVICES.filter { s -> s.paquet != null && pm.getLaunchIntentForPackage(s.paquet) != null }
        val derniere = prefs(ctx).getString("derniere", null)
        val triees = installees.sortedBy { if (it.id == derniere) 0 else 1 }
        return triees + listOf(null)
    }

    /** L'application choisie pour toujours : un id de `SERVICES`, `WEB`, ou `null` pour demander à chaque fois. */
    fun fixee(ctx: Context): String? = prefs(ctx).getString("toujours", null)

    fun fixer(ctx: Context, id: String?) {
        prefs(ctx).edit().apply { if (id == null) remove("toujours") else putString("toujours", id) }.apply()
    }

    fun parId(id: String): Service? = SERVICES.firstOrNull { it.id == id }

    /** Le texte cherché : « Artiste - Titre » sans le tiret, qu'une recherche lirait comme une exclusion. */
    fun texte(titre: String): String = titre.replace(" - ", " ").replace(Regex("\\s+"), " ").trim()

    /** Chercher dans `service`, ou sur le web si `null`. */
    fun chercher(ctx: Context, service: Service?, titre: String) {
        val q = texte(titre)
        prefs(ctx).edit().putString("derniere", service?.id ?: WEB).apply()
        if (service == null) {
            try {
                ctx.startActivity(Intent(Intent.ACTION_WEB_SEARCH).putExtra(android.app.SearchManager.QUERY, q))
            } catch (e: Exception) {
                ouvrir(ctx, "https://www.google.com/search?q=" + Uri.encode(q))
            }
            return
        }
        val code = Uri.encode(q)
        try {
            ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(service.appli(code))).setPackage(service.paquet))
        } catch (e: ActivityNotFoundException) {
            ouvrir(ctx, service.web(code))
        }
    }

    private fun ouvrir(ctx: Context, lien: String) {
        try {
            ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(lien)))
        } catch (_: Exception) {
        }
    }
}
