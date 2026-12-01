package org.unicornradio.app.lecture

import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * La minuterie d'extinction : dans tant de minutes, la lecture se met en
 * pause. L'écran programme, le service tient le geste de pause ; les deux
 * vivent dans le même processus, que le service en avant-plan garde en vie
 * tant que ça joue. Une seule minuterie, la dernière programmée gagne.
 *
 * La dernière minute, le son descend jusqu'au silence (`fondu`, de 1 à 0),
 * puis la pause ; le volume revient à son niveau juste après, et aussi
 * quand la minuterie est reprogrammée ou annulée pendant la descente.
 */
object Extinction {

    private val main = Handler(Looper.getMainLooper())

    /** L'échéance, en temps machine (`SystemClock.elapsedRealtime`), ou `null`. */
    @Volatile
    var fin: Long? = null
        private set

    /** Ce qui se passe à l'échéance : le service le pose, mettre en pause. */
    @Volatile
    var arret: (() -> Unit)? = null

    /** Ce qui règle le volume pendant la descente, de 1 (son normal) à 0 : le service le pose. */
    @Volatile
    var fondu: ((Float) -> Unit)? = null

    /** Vrai pendant la dernière minute, le son qui descend. */
    @Volatile
    var enFondu = false
        private set

    private val echeance = Runnable {
        main.removeCallbacks(descendre)
        // D'abord hors du fondu : la pause qui suit n'est pas un geste de l'utilisateur.
        enFondu = false
        fin = null
        arret?.invoke()
        fondu?.invoke(1f)
    }

    /** Chaque seconde de la dernière minute : le volume selon le temps qui reste, au carré pour l'oreille. */
    private val descendre = object : Runnable {
        override fun run() {
            val f = fin ?: return
            val reste = f - SystemClock.elapsedRealtime()
            if (reste <= 0) return
            enFondu = true
            val x = (reste / FONDU_MS.toFloat()).coerceIn(0f, 1f)
            fondu?.invoke(x * x)
            main.postDelayed(this, 1_000)
        }
    }

    /** S'arrêter dans `minutes` minutes ; zéro annule. */
    fun programmer(minutes: Int) {
        main.removeCallbacks(echeance)
        main.removeCallbacks(descendre)
        fin = null
        if (enFondu) {
            enFondu = false
            fondu?.invoke(1f)
        }
        if (minutes > 0) {
            fin = SystemClock.elapsedRealtime() + minutes * 60_000L
            main.postDelayed(echeance, minutes * 60_000L)
            main.postDelayed(descendre, (minutes * 60_000L - FONDU_MS).coerceAtLeast(0L))
        }
    }

    /** La durée de la descente du son, avant la pause. */
    private const val FONDU_MS = 60_000L

    fun annuler() = programmer(0)

    val active: Boolean
        get() = fin != null

    /** Les minutes qui restent, une au moins tant que c'est programmé. */
    val minutesRestantes: Int?
        get() = fin?.let { max(1, ((it - SystemClock.elapsedRealtime()) / 60_000.0).roundToInt()) }
}
