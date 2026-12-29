package org.unicornradio.app.lecture

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.util.Log
import org.unicornradio.app.fichier.Fichiers

/**
 * Identifier le morceau qui joue avec Shazam, s'il est installé (correctif
 * 079). L'application n'écoute rien et n'envoie rien : elle ouvre Shazam en
 * écoute, qui fait le reste. Au haut-parleur ou sur une enceinte, Shazam
 * écoute au micro ; au casque, il propose de capter le son du téléphone,
 * et Android demande alors à chaque fois l'autorisation et l'application à
 * capter (essai du 2026-12-28, Shazam 17.3.0). La réponse arrive dans une
 * notification de Shazam ; la radio continue.
 *
 * `START_TAGGING` n'est pas documentée, mais déclarée et ouverte aux autres
 * applications par Shazam 17.3.0 : elle lance l'écoute tout de suite. Si un
 * jour Shazam ne l'accepte plus, il est ouvert simplement.
 */
object Shazam {
    private const val PAQUET = "com.shazam.android"
    private const val ECOUTER = "com.shazam.android.intent.actions.START_TAGGING"

    fun installe(ctx: Context): Boolean = ctx.packageManager.getLaunchIntentForPackage(PAQUET) != null

    fun identifier(ctx: Context) {
        try {
            ctx.startActivity(Intent(ECOUTER).setPackage(PAQUET).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            Log.i(Fichiers.JOURNAL, "shazam : écoute demandée")
        } catch (e: ActivityNotFoundException) {
            val ouvrir = ctx.packageManager.getLaunchIntentForPackage(PAQUET) ?: return
            Log.i(Fichiers.JOURNAL, "shazam : écoute refusée, Shazam ouvert simplement")
            ctx.startActivity(ouvrir.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (e: SecurityException) {
            Log.w(Fichiers.JOURNAL, "shazam : ${e.message}")
        }
    }
}
