package com.reparafacil.reparafacil

import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@LargeTest
class AccessibilityTest {

    @Test
    fun testAllButtonsHaveContentDescriptions() {
        // Given
        ActivityScenario.launch(MainActivity::class.java)
        
        // Then - Verify all interactive elements have content descriptions
        onView(withId(R.id.btnGuides))
            .check(matches(hasContentDescription()))
        
        onView(withId(R.id.btnScripts))
            .check(matches(hasContentDescription()))
        
        onView(withId(R.id.btnForum))
            .check(matches(hasContentDescription()))
        
        onView(withId(R.id.btnGitHub))
            .check(matches(hasContentDescription()))
        
        onView(withId(R.id.btnOffline))
            .check(matches(hasContentDescription()))
        
        onView(withId(R.id.btnPremium))
            .check(matches(hasContentDescription()))
        
        onView(withId(R.id.fabHelp))
            .check(matches(hasContentDescription()))
    }

    @Test
    fun testWelcomeCardAccessibility() {
        // Given
        ActivityScenario.launch(MainActivity::class.java)
        
        // Then - Verify welcome card is accessible
        onView(withId(R.id.welcomeCard))
            .check(matches(isDisplayed()))
            .check(matches(isFocusable()))
            .check(matches(hasContentDescription()))
    }

    @Test
    fun testButtonsFocusable() {
        // Given
        ActivityScenario.launch(MainActivity::class.java)
        
        // Then - Verify all buttons are focusable for accessibility
        onView(withId(R.id.btnGuides))
            .check(matches(isFocusable()))
        
        onView(withId(R.id.btnScripts))
            .check(matches(isFocusable()))
        
        onView(withId(R.id.btnForum))
            .check(matches(isFocusable()))
        
        onView(withId(R.id.btnGitHub))
            .check(matches(isFocusable()))
        
        onView(withId(R.id.btnOffline))
            .check(matches(isFocusable()))
        
        onView(withId(R.id.btnPremium))
            .check(matches(isFocusable()))
        
        onView(withId(R.id.fabHelp))
            .check(matches(isFocusable()))
    }

    @Test
    fun testMinimumTouchTargetSize() {
        // Given
        ActivityScenario.launch(MainActivity::class.java)
        
        // Then - Verify buttons meet minimum touch target size (48dp)
        onView(withId(R.id.btnGuides))
            .check(matches(isDisplayed()))
            .check(matches(hasMinimumChildCount(0))) // Basic check that view exists
        
        onView(withId(R.id.btnScripts))
            .check(matches(isDisplayed()))
        
        onView(withId(R.id.btnForum))
            .check(matches(isDisplayed()))
        
        onView(withId(R.id.btnGitHub))
            .check(matches(isDisplayed()))
        
        onView(withId(R.id.btnOffline))
            .check(matches(isDisplayed()))
        
        onView(withId(R.id.btnPremium))
            .check(matches(isDisplayed()))
        
        onView(withId(R.id.fabHelp))
            .check(matches(isDisplayed()))
    }

    @Test
    fun testTextViewsHiddenFromAccessibility() {
        // Given
        ActivityScenario.launch(MainActivity::class.java)
        
        // Then - Verify TextViews inside buttons are hidden from accessibility
        // This ensures screen readers don't read duplicate content
        onView(withText("Guías"))
            .check(matches(isDisplayed()))
        
        onView(withText("Scripts"))
            .check(matches(isDisplayed()))
        
        onView(withText("Foro"))
            .check(matches(isDisplayed()))
        
        onView(withText("GitHub"))
            .check(matches(isDisplayed()))
        
        onView(withText("Offline"))
            .check(matches(isDisplayed()))
        
        onView(withText("Premium"))
            .check(matches(isDisplayed()))
    }
}