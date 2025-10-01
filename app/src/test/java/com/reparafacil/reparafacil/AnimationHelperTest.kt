package com.reparafacil.reparafacil

import android.view.View
import android.view.animation.Animation
import com.reparafacil.reparafacil.utils.AnimationHelper
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class AnimationHelperTest {

    @Mock
    private lateinit var mockView: View

    @Test
    fun testFadeIn() {
        // Given
        `when`(mockView.context).thenReturn(mock())
        
        // When
        AnimationHelper.fadeIn(mockView)
        
        // Then
        verify(mockView).startAnimation(any(Animation::class.java))
    }

    @Test
    fun testFadeOut() {
        // Given
        `when`(mockView.context).thenReturn(mock())
        
        // When
        AnimationHelper.fadeOut(mockView)
        
        // Then
        verify(mockView).startAnimation(any(Animation::class.java))
    }

    @Test
    fun testScaleButton() {
        // Given
        `when`(mockView.context).thenReturn(mock())
        
        // When
        AnimationHelper.scaleButton(mockView)
        
        // Then
        verify(mockView).startAnimation(any(Animation::class.java))
    }

    @Test
    fun testBounceIn() {
        // Given
        `when`(mockView.context).thenReturn(mock())
        
        // When
        AnimationHelper.bounceIn(mockView)
        
        // Then
        verify(mockView).startAnimation(any(Animation::class.java))
    }

    @Test
    fun testPulse() {
        // Given
        `when`(mockView.context).thenReturn(mock())
        
        // When
        AnimationHelper.pulse(mockView, 1.2f)
        
        // Then
        verify(mockView).startAnimation(any(Animation::class.java))
    }

    @Test
    fun testShake() {
        // Given
        `when`(mockView.context).thenReturn(mock())
        
        // When
        AnimationHelper.shake(mockView)
        
        // Then
        verify(mockView).startAnimation(any(Animation::class.java))
    }
}