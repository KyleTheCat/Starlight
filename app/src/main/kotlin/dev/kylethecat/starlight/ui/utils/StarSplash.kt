package dev.kylethecat.starlight.ui.utils

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.app.Activity
import android.os.SystemClock
import android.view.View
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen

/** Time the system splash keeps the star on screen: the length of the draw-in animation. */
private const val ENTRANCE_MS = 1000L
private const val SETTLE_MS = 250L
private const val FADE_MS = 250L

/**
 * Installs the Starlight! entrance. Call before super.onCreate().
 *
 * Android 12+ plays the animated star (draws itself, then fills). Older versions show the
 * static star. Either way the star then settles and the splash fades into the home screen.
 */
fun Activity.installStarSplash() {
    val start = SystemClock.uptimeMillis()
    val splash = installSplashScreen()
    splash.setKeepOnScreenCondition { SystemClock.uptimeMillis() - start < ENTRANCE_MS }
    splash.setOnExitAnimationListener { provider ->
        // iconView can be missing on some Android versions and throws instead of returning null.
        // Then the whole splash view settles, which looks the same on a plain black splash.
        val star = runCatching { provider.iconView }.getOrNull() ?: provider.view
        val settle =
            ObjectAnimator.ofPropertyValuesHolder(
                star,
                PropertyValuesHolder.ofFloat(View.SCALE_X, 1f, 1.07f, 1f),
                PropertyValuesHolder.ofFloat(View.SCALE_Y, 1f, 1.07f, 1f),
            ).setDuration(SETTLE_MS)
        val fade = ObjectAnimator.ofFloat(provider.view, View.ALPHA, 1f, 0f).setDuration(FADE_MS)
        AnimatorSet().apply {
            playSequentially(settle, fade)
            addListener(
                object : AnimatorListenerAdapter() {
                    override fun onAnimationEnd(animation: Animator) = provider.remove()
                },
            )
            start()
        }
    }
}
