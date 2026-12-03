package org.unicornradio.app.lecture

import java.util.Calendar

/**
 * Les jours fériés de France, calculés sans connexion : les fêtes à date
 * fixe, et celles qui suivent Pâques (le lundi de Pâques, l'Ascension, le
 * lundi de Pentecôte). Sans les jours propres à l'Alsace et à la Moselle,
 * ni ceux des outre-mer.
 */
object Feries {

    /** Vrai si le jour de `c`, à l'heure locale, est férié. */
    fun estFerie(c: Calendar): Boolean {
        val annee = c.get(Calendar.YEAR)
        val mois = c.get(Calendar.MONTH) + 1
        val jour = c.get(Calendar.DAY_OF_MONTH)
        if (Pair(mois, jour) in FIXES) return true
        val (moisP, jourP) = paques(annee)
        val p = Calendar.getInstance().apply { clear(); set(annee, moisP - 1, jourP) }
        val ici = Calendar.getInstance().apply { clear(); set(annee, mois - 1, jour) }
        // Des jours entiers : midi évite les décalages d'heure d'été.
        p.set(Calendar.HOUR_OF_DAY, 12)
        ici.set(Calendar.HOUR_OF_DAY, 12)
        val ecart = Math.round((ici.timeInMillis - p.timeInMillis) / 86_400_000.0).toInt()
        return ecart in APRES_PAQUES
    }

    /** 1er janvier, 1er et 8 mai, 14 juillet, 15 août, 1er et 11 novembre, 25 décembre. */
    private val FIXES = setOf(1 to 1, 5 to 1, 5 to 8, 7 to 14, 8 to 15, 11 to 1, 11 to 11, 12 to 25)

    /** Lundi de Pâques, Ascension, lundi de Pentecôte : les jours après Pâques. */
    private val APRES_PAQUES = setOf(1, 39, 50)

    /** Le dimanche de Pâques d'une année du calendrier grégorien (mois, jour) : le calcul de Meeus, Jones et Butcher. */
    fun paques(annee: Int): Pair<Int, Int> {
        val a = annee % 19
        val b = annee / 100
        val c = annee % 100
        val d = b / 4
        val e = b % 4
        val f = (b + 8) / 25
        val g = (b - f + 1) / 3
        val h = (19 * a + b - d - g + 15) % 30
        val i = c / 4
        val k = c % 4
        val l = (32 + 2 * e + 2 * i - h - k) % 7
        val m = (a + 11 * h + 22 * l) / 451
        val mois = (h + l - 7 * m + 114) / 31
        val jour = (h + l - 7 * m + 114) % 31 + 1
        return mois to jour
    }
}
