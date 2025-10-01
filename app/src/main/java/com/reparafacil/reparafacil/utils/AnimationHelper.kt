package com.reparafacil.reparafacil.utils

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.Context
import android.view.View
import android.view.animation.Animation
import android.view.animation.AnimationUtils
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import androidx.core.animation.doOnEnd
import androidx.core.animation.doOnStart
import com.reparafacil.reparafacil.R

/**
 * Utility class for managing animations throughout the application
 */
object AnimationHelper {

    // Animation durations
    const val DURATION_SHORT = 150L
    const val DURATION_MEDIUM = 300L
    const val DURATION_LONG = 600L

    /**
     * Fade in animation for views
     */
    fun fadeIn(view: View, duration: Long = DURATION_MEDIUM, onComplete: (() -> Unit)? = null) {
        view.alpha = 0f
        view.visibility = View.VISIBLE
        
        view.animate()
            .alpha(1f)
            .setDuration(duration)
            .setInterpolator(DecelerateInterpolator())
            .setListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    onComplete?.invoke()
                }
            })
    }

    /**
     * Fade out animation for views
     */
    fun fadeOut(view: View, duration: Long = DURATION_MEDIUM, onComplete: (() -> Unit)? = null) {
        view.animate()
            .alpha(0f)
            .setDuration(duration)
            .setListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    view.visibility = View.GONE
                    onComplete?.invoke()
                }
            })
    }

    /**
     * Scale animation for button press feedback
     */
    fun scaleButton(view: View, scale: Float = 1.05f, duration: Long = DURATION_SHORT) {
        view.animate()
            .scaleX(scale)
            .scaleY(scale)
            .setDuration(duration)
            .setInterpolator(DecelerateInterpolator())
            .withEndAction {
                view.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(duration)
                    .setInterpolator(DecelerateInterpolator())
                    .start()
            }
    }

    /**
     * Bounce animation for special elements like FAB
     */
    fun bounceIn(view: View, duration: Long = DURATION_LONG, onComplete: (() -> Unit)? = null) {
        view.scaleX = 0f
        view.scaleY = 0f
        view.alpha = 0f
        view.visibility = View.VISIBLE

        view.animate()
            .scaleX(1f)
            .scaleY(1f)
            .alpha(1f)
            .setDuration(duration)
            .setInterpolator(OvershootInterpolator())
            .setListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    onComplete?.invoke()
                }
            })
    }

    /**
     * Slide in from right animation
     */
    fun slideInFromRight(view: View, duration: Long = DURATION_MEDIUM, onComplete: (() -> Unit)? = null) {
        view.translationX = view.width.toFloat()
        view.visibility = View.VISIBLE
        
        view.animate()
            .translationX(0f)
            .setDuration(duration)
            .setInterpolator(DecelerateInterpolator())
            .setListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    onComplete?.invoke()
                }
            })
    }

    /**
     * Slide out to left animation
     */
    fun slideOutToLeft(view: View, duration: Long = DURATION_MEDIUM, onComplete: (() -> Unit)? = null) {
        view.animate()
            .translationX(-view.width.toFloat())
            .setDuration(duration)
            .setListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    view.visibility = View.GONE
                    view.translationX = 0f
                    onComplete?.invoke()
                }
            })
    }

    /**
     * Rotate animation for refresh or loading indicators
     */
    fun rotate(view: View, degrees: Float = 360f, duration: Long = DURATION_LONG, repeat: Boolean = false) {
        val animator = ObjectAnimator.ofFloat(view, "rotation", 0f, degrees)
        animator.duration = duration
        
        if (repeat) {
            animator.repeatCount = ValueAnimator.INFINITE
            animator.repeatMode = ValueAnimator.RESTART
        }
        
        animator.start()
    }

    /**
     * Pulse animation for attention-grabbing elements
     */
    fun pulse(view: View, scale: Float = 1.1f, duration: Long = DURATION_MEDIUM) {
        val scaleUp = ObjectAnimator.ofFloat(view, "scaleX", 1f, scale)
        val scaleUpY = ObjectAnimator.ofFloat(view, "scaleY", 1f, scale)
        val scaleDown = ObjectAnimator.ofFloat(view, "scaleX", scale, 1f)
        val scaleDownY = ObjectAnimator.ofFloat(view, "scaleY", scale, 1f)

        scaleUp.duration = duration / 2
        scaleUpY.duration = duration / 2
        scaleDown.duration = duration / 2
        scaleDownY.duration = duration / 2

        scaleUp.doOnEnd {
            scaleDown.start()
        }
        scaleUpY.doOnEnd {
            scaleDownY.start()
        }

        scaleUp.start()
        scaleUpY.start()
    }

    /**
     * Shake animation for error states
     */
    fun shake(view: View, intensity: Float = 10f, duration: Long = DURATION_MEDIUM) {
        val animator = ObjectAnimator.ofFloat(view, "translationX", 0f, intensity, -intensity, intensity, -intensity, 0f)
        animator.duration = duration
        animator.start()
    }

    /**
     * Load animation from resources
     */
    fun loadAnimation(context: Context, animRes: Int): Animation {
        return AnimationUtils.loadAnimation(context, animRes)
    }

    /**
     * Apply staggered animation to a list of views
     */
    fun staggeredFadeIn(views: List<View>, delayBetween: Long = 100L, duration: Long = DURATION_MEDIUM) {
        views.forEachIndexed { index, view ->
            view.alpha = 0f
            view.visibility = View.VISIBLE
            
            view.animate()
                .alpha(1f)
                .setDuration(duration)
                .setStartDelay(index * delayBetween)
                .setInterpolator(DecelerateInterpolator())
                .start()
        }
    }

    /**
     * Animate view height change
     */
    fun animateHeight(view: View, targetHeight: Int, duration: Long = DURATION_MEDIUM, onComplete: (() -> Unit)? = null) {
        val initialHeight = view.height
        val animator = ValueAnimator.ofInt(initialHeight, targetHeight)
        
        animator.addUpdateListener { animation ->
            val layoutParams = view.layoutParams
            layoutParams.height = animation.animatedValue as Int
            view.layoutParams = layoutParams
        }
        
        animator.duration = duration
        animator.doOnEnd { onComplete?.invoke() }
        animator.start()
    }

    /**
     * Cross-fade between two views
     */
    fun crossFade(viewOut: View, viewIn: View, duration: Long = DURATION_MEDIUM) {
        viewIn.alpha = 0f
        viewIn.visibility = View.VISIBLE

        viewIn.animate()
            .alpha(1f)
            .setDuration(duration)
            .setListener(null)

        viewOut.animate()
            .alpha(0f)
            .setDuration(duration)
            .setListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    viewOut.visibility = View.GONE
                }
            })
    }
}