package com.reparafacil.reparafacil

import android.content.Context
import android.view.View
import android.view.accessibility.AccessibilityManager
import com.reparafacil.reparafacil.utils.AccessibilityHelper
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.junit.MockitoJUnitRunner
import org.junit.Assert.*

@RunWith(MockitoJUnitRunner::class)
class AccessibilityHelperTest {

    @Mock
    private lateinit var mockContext: Context
    
    @Mock
    private lateinit var mockView: View
    
    @Mock
    private lateinit var mockAccessibilityManager: AccessibilityManager

    @Test
    fun testIsAccessibilityEnabled_whenEnabled_returnsTrue() {
        // Given
        `when`(mockContext.getSystemService(Context.ACCESSIBILITY_SERVICE))
            .thenReturn(mockAccessibilityManager)
        `when`(mockAccessibilityManager.isEnabled).thenReturn(true)
        
        // When
        val result = AccessibilityHelper.isAccessibilityEnabled(mockContext)
        
        // Then
        assertTrue(result)
    }

    @Test
    fun testIsAccessibilityEnabled_whenDisabled_returnsFalse() {
        // Given
        `when`(mockContext.getSystemService(Context.ACCESSIBILITY_SERVICE))
            .thenReturn(mockAccessibilityManager)
        `when`(mockAccessibilityManager.isEnabled).thenReturn(false)
        
        // When
        val result = AccessibilityHelper.isAccessibilityEnabled(mockContext)
        
        // Then
        assertFalse(result)
    }

    @Test
    fun testSetContentDescription() {
        // Given
        val description = "Test description"
        
        // When
        AccessibilityHelper.setContentDescription(mockView, description)
        
        // Then
        verify(mockView).contentDescription = description
    }

    @Test
    fun testMakeViewFocusable() {
        // When
        AccessibilityHelper.makeViewFocusable(mockView)
        
        // Then
        verify(mockView).isFocusable = true
        verify(mockView).isFocusableInTouchMode = true
    }

    @Test
    fun testHideFromAccessibility() {
        // When
        AccessibilityHelper.hideFromAccessibility(mockView)
        
        // Then
        verify(mockView).importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    @Test
    fun testSetupAccessibilityForCard() {
        // Given
        val title = "Card Title"
        val description = "Card Description"
        
        // When
        AccessibilityHelper.setupAccessibilityForCard(mockView, title, description)
        
        // Then
        verify(mockView).contentDescription = "$title. $description"
        verify(mockView).isFocusable = true
        verify(mockView).isClickable = true
    }

    @Test
    fun testSetupAccessibilityForButton() {
        // Given
        val buttonText = "Click me"
        val action = "Opens settings"
        
        // When
        AccessibilityHelper.setupAccessibilityForButton(mockView, buttonText, action)
        
        // Then
        verify(mockView).contentDescription = "$buttonText. $action"
        verify(mockView).isFocusable = true
    }
}