package org.unicornradio.app.lecture

import org.unicornradio.app.R
import java.util.Calendar

/**
 * Le logo des jours de fête, comme le fait la page d'un moteur de recherche :
 * dans la barre de l'accueil, sur le lecteur d'une station sans logo, dans
 * les notifications. L'icône de l'application, elle, ne change pas : Android
 * la recharge mal, raccourcis et widget pouvaient disparaître.
 *
 * **Une seule table**, `FETES`, que lisent le logo du jour et la page des
 * logos (un appui long sur celui de la barre). Une fête de plus : son image
 * en `drawable-*dpi/logo_….png`, aux tailles de `logo.png`, la grande en
 * `drawable-nodpi/logo_…_grand.webp`, son nom en `values` et `values-fr`, son
 * texte dans `docs/fetes/textes-fr.md` et `textes-en.md` (passé en
 * ressources par `docs/fetes/vers-strings.py`), et une ligne dans `FETES`.
 *
 * **Les fêtes chrétiennes d'abord**, décidé le 2026-12-23 : quand deux fêtes
 * tombent le même jour, la première de la table l'emporte. « L'application
 * célèbre tout, mais garde une identité. »
 */
object Fetes {

    /**
     * Une fête : son nom, ses deux images, le nom de la petite pour une
     * adresse `android.resource://`, son texte (d'où elle vient, comment on
     * la fête, lu sous le logo en grand), ses vrais jours quand le logo paraît
     * plus longtemps (Noël le 25, affiché du 22 au 25), et les jours où le
     * logo paraît. La page des logos dit les vrais jours : la date est
     * instructive, pas la plage d'affichage.
     */
    class Fete(
        val nom: Int, val logo: Int, val grand: Int, val ressource: String, val texte: Int,
        val vraie: ((Calendar) -> Boolean)? = null,
        val tombe: (Calendar) -> Boolean,
    )

    /** Le logo de tous les jours, quand aucune fête ne tombe. */
    val ORDINAIRE = Fete(R.string.app_name, R.drawable.logo, R.drawable.logo_grand, "logo", R.string.texte_app) { true }

    /** Par priorité : la première qui tombe un jour l'emporte. */
    val FETES = listOf(
        // Noël : le 25 décembre ; le logo du 22 au 25 inclus.
        Fete(R.string.fete_noel, R.drawable.logo_noel, R.drawable.logo_noel_grand, "logo_noel", R.string.texte_noel, vraie = { c -> mois(c) == 12 && jour(c) == 25 }) { c ->
            mois(c) == 12 && jour(c) in 22..25
        },
        // Pâques : le dimanche ; le logo du lundi qui précède au lundi de Pâques inclus.
        Fete(R.string.fete_paques, R.drawable.logo_paques, R.drawable.logo_paques_grand, "logo_paques", R.string.texte_paques, vraie = { c -> ecartAPaques(c) == 0 }) { c ->
            ecartAPaques(c) in -6..1
        },
        // Mardi gras : 47 jours avant Pâques.
        Fete(R.string.fete_mardi_gras, R.drawable.logo_mardi_gras, R.drawable.logo_mardi_gras_grand, "logo_mardi_gras", R.string.texte_mardi_gras) { c ->
            ecartAPaques(c) == -47
        },
        // La Chandeleur : le 2 février.
        Fete(R.string.fete_chandeleur, R.drawable.logo_chandeleur, R.drawable.logo_chandeleur_grand, "logo_chandeleur", R.string.texte_chandeleur) { c ->
            mois(c) == 2 && jour(c) == 2
        },
        // Le nouvel an : le 1er janvier ; le logo le 31 décembre et le 1er janvier.
        Fete(R.string.fete_nouvel_an, R.drawable.logo_nouvel_an, R.drawable.logo_nouvel_an_grand, "logo_nouvel_an", R.string.texte_nouvel_an, vraie = { c -> mois(c) == 1 && jour(c) == 1 }) { c ->
            (mois(c) == 12 && jour(c) == 31) || (mois(c) == 1 && jour(c) == 1)
        },
        // L'Épiphanie : le 6 janvier (en France, l'Église la fête le dimanche entre le 2 et le 8).
        Fete(R.string.fete_epiphanie, R.drawable.logo_epiphanie, R.drawable.logo_epiphanie_grand, "logo_epiphanie", R.string.texte_epiphanie) { c ->
            mois(c) == 1 && jour(c) == 6
        },
        // La journée mondiale de la radio (Unesco) : le 13 février.
        Fete(R.string.fete_radio, R.drawable.logo_radio, R.drawable.logo_radio_grand, "logo_radio", R.string.texte_radio) { c ->
            mois(c) == 2 && jour(c) == 13
        },
        // La Saint-Valentin : le 14 février.
        Fete(R.string.fete_saint_valentin, R.drawable.logo_saint_valentin, R.drawable.logo_saint_valentin_grand, "logo_saint_valentin", R.string.texte_saint_valentin) { c ->
            mois(c) == 2 && jour(c) == 14
        },
        // Le nouvel an chinois : le premier jour du premier mois du calendrier chinois ; le logo de la veille
        // au troisième jour. Sous Mardi gras, la Chandeleur et la Saint-Valentin, qu'il croise certaines années.
        Fete(R.string.fete_nouvel_an_chinois, R.drawable.logo_nouvel_an_chinois, R.drawable.logo_nouvel_an_chinois_grand, "logo_nouvel_an_chinois", R.string.texte_nouvel_an_chinois,
            vraie = { c -> estLeNouvelAnChinois(c) }) { c ->
            (-1..2).any { n -> estLeNouvelAnChinois(decale(c, -n)) }
        },
        // L'anniversaire d'Unicorn-Radio : le 29 octobre, la première version (0.9.3) en 2026.
        Fete(R.string.fete_anniversaire, R.drawable.logo_anniversaire, R.drawable.logo_anniversaire_grand, "logo_anniversaire", R.string.texte_anniversaire) { c ->
            mois(c) == 10 && jour(c) == 29
        },
        // Halloween : le 31 octobre.
        Fete(R.string.fete_halloween, R.drawable.logo_halloween, R.drawable.logo_halloween_grand, "logo_halloween", R.string.texte_halloween) { c ->
            mois(c) == 10 && jour(c) == 31
        },
        // La fête nationale des Philippines : le 12 juin.
        Fete(R.string.fete_philippines, R.drawable.logo_philippines, R.drawable.logo_philippines_grand, "logo_philippines", R.string.texte_philippines) { c ->
            mois(c) == 6 && jour(c) == 12
        },
        // Le poisson d'avril : le 1er avril.
        Fete(R.string.fete_poisson, R.drawable.logo_poisson, R.drawable.logo_poisson_grand, "logo_poisson", R.string.texte_poisson) { c ->
            mois(c) == 4 && jour(c) == 1
        },
        // Le printemps : le 22 mars.
        Fete(R.string.fete_printemps, R.drawable.logo_printemps, R.drawable.logo_printemps_grand, "logo_printemps", R.string.texte_printemps) { c ->
            mois(c) == 3 && jour(c) == 22
        },
        // La fête des mères, en France : le dernier dimanche de mai, le premier de juin si c'est la Pentecôte.
        Fete(R.string.fete_meres, R.drawable.logo_meres, R.drawable.logo_meres_grand, "logo_meres", R.string.texte_meres) { c ->
            estLaFeteDesMeres(c)
        },
        // La fête des pères : le troisième dimanche de juin.
        Fete(R.string.fete_peres, R.drawable.logo_peres, R.drawable.logo_peres_grand, "logo_peres", R.string.texte_peres) { c ->
            mois(c) == 6 && c.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY && jour(c) in 15..21
        },
        // La fête de la musique : le 21 juin.
        Fete(R.string.fete_musique, R.drawable.logo_musique, R.drawable.logo_musique_grand, "logo_musique", R.string.texte_musique) { c ->
            mois(c) == 6 && jour(c) == 21
        },
        // L'été : le 22 juin.
        Fete(R.string.fete_ete, R.drawable.logo_ete, R.drawable.logo_ete_grand, "logo_ete", R.string.texte_ete) { c ->
            mois(c) == 6 && jour(c) == 22
        },
        // La fête nationale des États-Unis : le 4 juillet.
        Fete(R.string.fete_usa, R.drawable.logo_usa, R.drawable.logo_usa_grand, "logo_usa", R.string.texte_usa) { c ->
            mois(c) == 7 && jour(c) == 4
        },
        // La fête nationale : le 14 juillet.
        Fete(R.string.fete_france, R.drawable.logo_france, R.drawable.logo_france_grand, "logo_france", R.string.texte_france) { c ->
            mois(c) == 7 && jour(c) == 14
        },
        // La journée internationale de la paix (ONU) : le 21 septembre.
        Fete(R.string.fete_paix, R.drawable.logo_paix, R.drawable.logo_paix_grand, "logo_paix", R.string.texte_paix) { c ->
            mois(c) == 9 && jour(c) == 21
        },
        // L'automne : le 22 septembre.
        Fete(R.string.fete_automne, R.drawable.logo_automne, R.drawable.logo_automne_grand, "logo_automne", R.string.texte_automne) { c ->
            mois(c) == 9 && jour(c) == 22
        },
        // L'hiver : le 21 décembre, la veille de Noël.
        Fete(R.string.fete_hiver, R.drawable.logo_hiver, R.drawable.logo_hiver_grand, "logo_hiver", R.string.texte_hiver) { c ->
            mois(c) == 12 && jour(c) == 21
        },
        // Hanoukka : huit jours à partir du 25 kislev du calendrier hébraïque.
        Fete(R.string.fete_hanoukka, R.drawable.logo_hanoukka, R.drawable.logo_hanoukka_grand, "logo_hanoukka", R.string.texte_hanoukka) { c ->
            joursDeHanoukka(c) in 0..7
        },
        // L'Aïd el-Fitr : le 1er chawwal du calendrier musulman (Umm al-Qura ; un jour d'écart possible selon les pays).
        Fete(R.string.fete_aid, R.drawable.logo_aid, R.drawable.logo_aid_grand, "logo_aid", R.string.texte_aid) { c ->
            estLAidElFitr(c)
        },
    )

    /** La fête du jour, à l'heure locale, ou le logo de tous les jours. */
    fun duJour(c: Calendar = Calendar.getInstance()): Fete = FETES.firstOrNull { it.tombe(c) } ?: ORDINAIRE

    /**
     * Pour la page des logos : celui de tous les jours, puis les fêtes dans
     * l'ordre de leurs prochains vrais jours.
     */
    fun tous(depuis: Calendar = Calendar.getInstance()): List<Fete> {
        val p = prochaines(depuis)
        return listOf(ORDINAIRE) + FETES.sortedBy { p[it]?.first?.timeInMillis ?: Long.MAX_VALUE }
    }

    /** Les prochains vrais jours d'une fête, ceux en cours compris ; `null` pour le logo de tous les jours. */
    fun prochaine(f: Fete, depuis: Calendar = Calendar.getInstance()): Pair<Calendar, Calendar>? = prochaines(depuis)[f]

    /**
     * Pour chaque fête, ses prochains vrais jours, premier et dernier, à
     * midi : la suite de jours qui se termine aujourd'hui ou après. Pendant
     * que son logo paraît, celle de cette fois-ci, même passée (le lundi de
     * Pâques, le dimanche de la veille). La vraie date est dite même les
     * années où une fête prioritaire cache le logo.
     */
    fun prochaines(depuis: Calendar = Calendar.getInstance()): Map<Fete, Pair<Calendar, Calendar>> = synchronized(this) {
        // Calculé une fois par jour : à l'ouverture de l'application, en arrière-plan (`preparer`) ;
        // la page des logos le lit. Un autre jour (l'application restée ouverte après minuit) : recalculé.
        val clef = depuis.get(Calendar.YEAR) * 1000 + depuis.get(Calendar.DAY_OF_YEAR)
        memo?.takeIf { it.first == clef }?.second ?: calculer(depuis).also { memo = clef to it }
    }

    @Volatile
    private var memo: Pair<Int, Map<Fete, Pair<Calendar, Calendar>>>? = null

    /** À l'ouverture de l'application, hors du fil de l'écran : la page des logos s'ouvrira sans attendre. */
    fun preparer() {
        prochaines()
    }

    private fun calculer(depuis: Calendar): Map<Fete, Pair<Calendar, Calendar>> {
        val midi = (depuis.clone() as Calendar).apply { set(Calendar.HOUR_OF_DAY, 12); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0) }
        val jours = (-10..400).map { n -> n to decale(midi, n) }
        val duJourIci = duJour(midi)
        val trouvees = HashMap<Fete, Pair<Calendar, Calendar>>()
        for (f in FETES) {
            val vraie = f.vraie ?: f.tombe
            var debut: Calendar? = null
            var fin: Calendar? = null
            var passee: Pair<Calendar, Calendar>? = null
            for ((n, j) in jours) {
                if (vraie(j)) {
                    if (debut == null) debut = j
                    fin = j
                } else if (debut != null) {
                    // Une suite finie hier ou avant : passée ; aujourd'hui ou après : la prochaine.
                    if (n - 1 >= 0) { trouvees[f] = debut to fin!!; break }
                    passee = debut to fin!!
                    debut = null
                }
            }
            if (f !in trouvees && debut != null) trouvees[f] = debut to fin!!
            if (duJourIci === f && passee != null) trouvees[f] = passee
        }
        return trouvees
    }

    private fun decale(c: Calendar, n: Int) = (c.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, n) }

    /** Le logo du jour. */
    fun logo(c: Calendar = Calendar.getInstance()): Int = duJour(c).logo

    /** Le même en grand, 720 pixels : le logo ouvert d'un appui, le coin du mode télé. */
    fun logoGrand(c: Calendar = Calendar.getInstance()): Int = duJour(c).grand

    /** Le nom de la ressource du logo du jour, pour une adresse `android.resource://`. */
    fun nomDuLogo(c: Calendar = Calendar.getInstance()): String = duJour(c).ressource

    /** Le dernier dimanche de mai, ou le premier de juin quand celui de mai est la Pentecôte (Pâques + 49). */
    private fun estLaFeteDesMeres(c: Calendar): Boolean {
        if (c.get(Calendar.DAY_OF_WEEK) != Calendar.SUNDAY) return false
        val annee = c.get(Calendar.YEAR)
        val dernier = Calendar.getInstance().apply { clear(); set(annee, Calendar.MAY, 31, 12, 0) }
        while (dernier.get(Calendar.DAY_OF_WEEK) != Calendar.SUNDAY) dernier.add(Calendar.DAY_OF_YEAR, -1)
        val pentecote = ecartAPaques(dernier) == 49
        val voulu = if (pentecote) (dernier.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 7) } else dernier
        return mois(c) == voulu.get(Calendar.MONTH) + 1 && jour(c) == voulu.get(Calendar.DAY_OF_MONTH)
    }

    // Les fêtes des autres calendriers, une fois par année grégorienne : le calendrier chinois d'Android
    // fait des calculs astronomiques, lents ; le choix du logo du jour, refait chaque seconde en mode
    // télé, et la page des logos, qui essaie quatre cents jours, ne repassent plus par lui.
    private val nouvelAnChinois = HashMap<Int, Int>()
    private val hanoukka = HashMap<Int, Calendar>()
    private val aid = HashMap<Int, Set<Int>>()

    private fun jourDeLAnnee(c: Calendar) = c.get(Calendar.DAY_OF_YEAR)

    /** Le premier jour du premier mois du calendrier chinois, entre le 21 janvier et le 20 février. */
    private fun estLeNouvelAnChinois(c: Calendar): Boolean {
        val annee = c.get(Calendar.YEAR)
        val jour = synchronized(nouvelAnChinois) {
            nouvelAnChinois.getOrPut(annee) {
                val j = Calendar.getInstance().apply { clear(); set(annee, Calendar.JANUARY, 20, 12, 0) }
                val ch = android.icu.util.ChineseCalendar()
                var trouve = -1
                for (n in 0..32) {
                    ch.timeInMillis = j.timeInMillis
                    if (ch.get(android.icu.util.ChineseCalendar.MONTH) == 0 && ch.get(android.icu.util.ChineseCalendar.DAY_OF_MONTH) == 1 &&
                        ch.get(android.icu.util.ChineseCalendar.IS_LEAP_MONTH) == 0) { trouve = jourDeLAnnee(j); break }
                    j.add(Calendar.DAY_OF_YEAR, 1)
                }
                trouve
            }
        }
        return jourDeLAnnee(c) == jour
    }

    /** Le premier jour de Hanoukka qui tombe en fin de l'année grégorienne `annee` : le 25 kislev. */
    private fun debutDeHanoukka(annee: Int): Calendar = synchronized(hanoukka) {
        hanoukka.getOrPut(annee) {
            val h = android.icu.util.HebrewCalendar().apply {
                timeInMillis = Calendar.getInstance().apply { clear(); set(annee, Calendar.DECEMBER, 1, 12, 0) }.timeInMillis
            }
            val k = android.icu.util.HebrewCalendar(h.get(android.icu.util.HebrewCalendar.EXTENDED_YEAR), android.icu.util.HebrewCalendar.KISLEV, 25)
            Calendar.getInstance().apply { timeInMillis = k.timeInMillis; set(Calendar.HOUR_OF_DAY, 12) }
        }
    }

    /** Les jours depuis le premier jour de Hanoukka (celui de l'année, ou de la précédente en janvier) : 0 le premier. */
    private fun joursDeHanoukka(c: Calendar): Int {
        val annee = c.get(Calendar.YEAR)
        var debut = debutDeHanoukka(annee)
        val ici = Calendar.getInstance().apply { clear(); set(annee, c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH), 12, 0) }
        if (ici.before(debut)) debut = debutDeHanoukka(annee - 1)
        return Math.round((ici.timeInMillis - debut.timeInMillis) / 86_400_000.0).toInt()
    }

    /**
     * Le 1er chawwal du calendrier musulman, d'après les tables Umm al-Qura.
     * L'année musulmane est plus courte de onze jours : une année grégorienne
     * en a parfois deux (en 2033).
     */
    private fun estLAidElFitr(c: Calendar): Boolean {
        val annee = c.get(Calendar.YEAR)
        val jours = synchronized(aid) {
            aid.getOrPut(annee) {
                fun islamique() = android.icu.util.IslamicCalendar().apply {
                    calculationType = android.icu.util.IslamicCalendar.CalculationType.ISLAMIC_UMALQURA
                }
                val premier = islamique().apply {
                    timeInMillis = Calendar.getInstance().apply { clear(); set(annee, Calendar.JANUARY, 1, 12, 0) }.timeInMillis
                }
                val an = premier.get(android.icu.util.IslamicCalendar.EXTENDED_YEAR)
                (an..an + 1).mapNotNull { a ->
                    val i = islamique().apply {
                        clear()
                        set(android.icu.util.IslamicCalendar.EXTENDED_YEAR, a)
                        set(android.icu.util.IslamicCalendar.MONTH, android.icu.util.IslamicCalendar.SHAWWAL)
                        set(android.icu.util.IslamicCalendar.DAY_OF_MONTH, 1)
                        set(android.icu.util.IslamicCalendar.HOUR_OF_DAY, 12)
                    }
                    val g = Calendar.getInstance().apply { timeInMillis = i.timeInMillis }
                    if (g.get(Calendar.YEAR) == annee) jourDeLAnnee(g) else null
                }.toSet()
            }
        }
        return jourDeLAnnee(c) in jours
    }

    private fun mois(c: Calendar) = c.get(Calendar.MONTH) + 1
    private fun jour(c: Calendar) = c.get(Calendar.DAY_OF_MONTH)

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
