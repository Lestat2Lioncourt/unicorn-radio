package org.unicornradio.app.lecture

import org.unicornradio.app.R
import java.util.Calendar

/**
 * Le logo des jours de fête, comme le fait la page d'un moteur de recherche :
 * dans la barre de l'accueil, sur le lecteur d'une station sans logo, dans
 * les notifications. L'icône de l'application, elle, ne change pas : Android
 * la recharge mal, raccourcis et widget pouvaient disparaître.
 *
 * Une fête de plus : son image en `drawable-*dpi/logo_….png`, aux tailles de
 * `logo.png`, la grande en `drawable-nodpi/logo_…_grand.webp`, et une ligne
 * dans `logo()`, `logoGrand()` et `nomDuLogo()`.
 */
object Fetes {

    /** Le logo du jour, à l'heure locale. */
    fun logo(c: Calendar = Calendar.getInstance()): Int {
        val mois = c.get(Calendar.MONTH) + 1
        val jour = c.get(Calendar.DAY_OF_MONTH)
        return when {
            // Noël : du 20 au 25 décembre inclus.
            mois == 12 && jour in 20..25 -> R.drawable.logo_noel
            // Le nouvel an : le 31 décembre et le 1er janvier.
            (mois == 12 && jour == 31) || (mois == 1 && jour == 1) -> R.drawable.logo_nouvel_an
            // Pâques : du lundi qui précède au lundi de Pâques inclus.
            ecartAPaques(c) in -6..1 -> R.drawable.logo_paques
            else -> R.drawable.logo
        }
    }

    /** Le même en grand, 720 pixels : le logo ouvert d'un appui, le coin du mode télé. */
    fun logoGrand(c: Calendar = Calendar.getInstance()): Int = when (logo(c)) {
        R.drawable.logo_noel -> R.drawable.logo_noel_grand
        R.drawable.logo_nouvel_an -> R.drawable.logo_nouvel_an_grand
        R.drawable.logo_paques -> R.drawable.logo_paques_grand
        else -> R.drawable.logo_grand
    }

    /** Le nom de la ressource du logo du jour, pour une adresse `android.resource://`. */
    fun nomDuLogo(c: Calendar = Calendar.getInstance()): String = when (logo(c)) {
        R.drawable.logo_noel -> "logo_noel"
        R.drawable.logo_nouvel_an -> "logo_nouvel_an"
        R.drawable.logo_paques -> "logo_paques"
        else -> "logo"
    }

    /** Les jours entre Pâques de l'année et le jour de `c` : négatif avant, 0 le dimanche de Pâques. */
    private fun ecartAPaques(c: Calendar): Int {
        val annee = c.get(Calendar.YEAR)
        val (moisP, jourP) = Feries.paques(annee)
        // Des jours entiers : midi évite les décalages d'heure d'été.
        val p = Calendar.getInstance().apply { clear(); set(annee, moisP - 1, jourP, 12, 0) }
        val ici = Calendar.getInstance().apply { clear(); set(annee, c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH), 12, 0) }
        return Math.round((ici.timeInMillis - p.timeInMillis) / 86_400_000.0).toInt()
    }
}
