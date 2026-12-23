package org.unicornradio.app

import android.app.Dialog
import android.app.Presentation
import android.content.Context
import android.content.pm.ActivityInfo
import android.graphics.Color
import android.hardware.display.DisplayManager
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.text.TextUtils
import android.view.Display
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextClock
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import coil.load
import org.unicornradio.app.lecture.ServiceLecture
import org.unicornradio.app.lecture.Spectre

/**
 * Le mode télé : de quoi être vu de loin. Le spectre en grand, le logo, le
 * nom et le titre en gros, l'heure dans un coin, sur fond noir, l'écran
 * gardé allumé.
 *
 * Sur le téléphone, il prend tout l'écran, barres d'Android cachées, en
 * paysage. Avec un second écran branché (câble USB-C vers HDMI, Miracast),
 * il s'y affiche, et le téléphone reste libre ; un écran recopié (un
 * Chromecast) n'est pas un second écran, il montre ce que montre le
 * téléphone. La même vue servira sur une box Android TV.
 */
object ModeTele {

    /** Ce qui joue, relu chaque seconde. */
    class Affiche(val nom: String, val titre: String?, val logo: Uri?)

    /** Le mode télé sur un second écran, s'il est ouvert. */
    private var surEcran: Presentation? = null

    val surUnSecondEcran: Boolean
        get() = surEcran?.isShowing == true

    private fun secondEcran(ctx: Context): Display? =
        (ctx.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager)
            .getDisplays(DisplayManager.DISPLAY_CATEGORY_PRESENTATION).firstOrNull()

    /** Ouvrir : sur le second écran s'il y en a un, sinon sur le téléphone. */
    fun ouvrir(a: AppCompatActivity, affiche: () -> Affiche) {
        Spectre.charger(a)
        val ecran = secondEcran(a)
        if (ecran != null) {
            fermerLeSecondEcran()
            val p = Presentation(a, ecran)
            val vue = construire(p.context, affiche, son = Son.MONTRE) { }
            p.setContentView(vue.racine)
            p.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            p.setOnDismissListener { vue.arreter(); if (surEcran === p) surEcran = null }
            try {
                p.show()
                surEcran = p
                Toast.makeText(a, a.getString(R.string.tele_sur_l_ecran, ecran.name), Toast.LENGTH_SHORT).show()
                return
            } catch (e: WindowManager.InvalidDisplayException) {
                vue.arreter()
            }
        }
        surLeTelephone(a, affiche)
    }

    fun fermerLeSecondEcran() {
        surEcran?.dismiss()
        surEcran = null
    }

    private fun surLeTelephone(a: AppCompatActivity, affiche: () -> Affiche) {
        val fenetre = Dialog(a, android.R.style.Theme_Black_NoTitleBar_Fullscreen)
        val vue = construire(a, affiche, son = Son.BOUTON) { fenetre.dismiss() }
        vue.racine.setOnLongClickListener { ReglagesSon.spectre(a) { vue.spectre.relancer() }; true }
        fenetre.setContentView(vue.racine)
        val w = fenetre.window
        w?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        // En paysage, le temps du mode télé ; l'orientation d'avant revient en sortant.
        val avant = a.requestedOrientation
        a.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        fenetre.setOnDismissListener {
            vue.arreter()
            a.requestedOrientation = avant
        }
        fenetre.show()
        // Les barres d'Android cachées ; un glissement du bord les montre un instant.
        if (w != null) {
            WindowCompat.setDecorFitsSystemWindows(w, false)
            WindowInsetsControllerCompat(w, w.decorView).apply {
                hide(WindowInsetsCompat.Type.systemBars())
                systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        }
    }

    internal class Vue(val racine: View, val spectre: VueSpectre, val arreter: () -> Unit)

    /**
     * Le haut-parleur en haut à gauche : un bouton sur le téléphone ; sur un
     * second écran, qu'on ne touche pas, l'icône barrée seulement quand le
     * son est coupé ; rien sur l'écran du réveil.
     */
    internal enum class Son { AUCUN, BOUTON, MONTRE }

    /** La vue du mode télé ; l'écran du réveil la reprend, ses boutons par-dessus. */
    internal fun construire(ctx: Context, affiche: () -> Affiche, son: Son = Son.AUCUN, surAppui: () -> Unit): Vue {
        fun dp(v: Int) = (v * ctx.resources.displayMetrics.density).toInt()
        val marge = dp(32)
        val fond = FrameLayout(ctx).apply { setBackgroundColor(Color.BLACK) }

        val spectre = VueSpectre(ctx)
        fond.addView(spectre, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT).apply {
            setMargins(marge, dp(72), marge, dp(170))
        })

        val heure = TextClock(ctx).apply {
            format12Hour = "h:mm"
            format24Hour = "HH:mm"
            setTextColor(Color.argb(220, 255, 255, 255))
            textSize = 30f
        }
        fond.addView(heure, FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP or Gravity.END).apply {
            setMargins(0, dp(16), marge, 0)
        })

        val hautParleur = ImageView(ctx).apply {
            setColorFilter(Color.argb(220, 255, 255, 255))
            setPadding(dp(12), dp(12), dp(12), dp(12))
            visibility = View.GONE
            if (son == Son.BOUTON) {
                setBackgroundResource(android.R.drawable.list_selector_background)
                isClickable = true
                setOnClickListener {
                    ServiceLecture.enCours?.couperLeSon(!ServiceLecture.sonCoupe)
                    montrerLeSon(this, son)
                }
            }
        }
        fond.addView(hautParleur, FrameLayout.LayoutParams(dp(72), dp(72), Gravity.TOP or Gravity.START).apply {
            setMargins(marge - dp(12), dp(4), 0, 0)
        })

        // En bas : le logo (ou les initiales), le nom, le titre.
        val cadreLogo = FrameLayout(ctx)
        val initiales = TextView(ctx).apply {
            setBackgroundResource(R.drawable.cercle)
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            textSize = 40f
        }
        val logo = ImageView(ctx).apply { scaleType = ImageView.ScaleType.CENTER_INSIDE }
        cadreLogo.addView(initiales, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
        cadreLogo.addView(logo, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
        val nom = TextView(ctx).apply {
            setTextColor(Color.WHITE); textSize = 36f; setSingleLine(); ellipsize = TextUtils.TruncateAt.END
            setTypeface(typeface, android.graphics.Typeface.BOLD)
        }
        val titre = TextView(ctx).apply {
            setTextColor(Color.argb(210, 255, 255, 255)); textSize = 24f; maxLines = 2; ellipsize = TextUtils.TruncateAt.END
        }
        val textes = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), 0, 0, 0)
            addView(nom); addView(titre)
        }
        val bas = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(marge, 0, marge, dp(24))
            addView(cadreLogo, LinearLayout.LayoutParams(dp(120), dp(120)))
            addView(textes, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        }
        // En bas à droite, le logo d'Unicorn-Radio, celui du jour : un peu plus petit que celui de la station.
        val logoDuJour = ImageView(ctx).apply { scaleType = ImageView.ScaleType.FIT_CENTER }
        bas.addView(logoDuJour, LinearLayout.LayoutParams(dp(96), dp(96)).apply { marginStart = dp(24) })
        fond.addView(bas, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM))
        fond.setOnClickListener { surAppui() }

        val minuterie = Handler(Looper.getMainLooper())
        var logoMontre: Uri? = null
        var logoDuJourMontre = 0
        var premier = true
        val ecrire = object : Runnable {
            override fun run() {
                val a = affiche()
                nom.text = a.nom
                titre.text = a.titre ?: ""
                titre.visibility = if (a.titre.isNullOrBlank()) View.GONE else View.VISIBLE
                initiales.text = a.nom.split(Regex("\\s+")).filter { it.isNotEmpty() }
                    .take(2).joinToString("") { it.first().uppercaseChar().toString() }
                if (premier || a.logo != logoMontre) {
                    premier = false
                    logoMontre = a.logo
                    initiales.visibility = View.VISIBLE
                    if (a.logo != null) logo.load(a.logo) { listener(onSuccess = { _, _ -> initiales.visibility = View.GONE }) }
                    else logo.setImageDrawable(null)
                }
                montrerLeSon(hautParleur, son)
                val duJour = org.unicornradio.app.lecture.Fetes.logoGrand()
                if (duJour != logoDuJourMontre) { logoDuJourMontre = duJour; logoDuJour.setImageResource(duJour) }
                minuterie.postDelayed(this, 1_000)
            }
        }
        ecrire.run()
        return Vue(fond, spectre) { minuterie.removeCallbacks(ecrire) }
    }

    private fun montrerLeSon(v: ImageView, son: Son) {
        val coupe = ServiceLecture.sonCoupe
        v.visibility = when (son) {
            Son.AUCUN -> View.GONE
            Son.BOUTON -> View.VISIBLE
            Son.MONTRE -> if (coupe) View.VISIBLE else View.GONE
        }
        v.setImageResource(if (coupe) R.drawable.ic_son_coupe else R.drawable.ic_son)
        v.contentDescription = v.context.getString(if (coupe) R.string.remettre_le_son else R.string.couper_le_son)
    }
}
