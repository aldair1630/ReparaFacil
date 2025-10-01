package com.reparafacil.reparafacil

import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@LargeTest
class MainActivityTest {

    @Test
    fun testMainActivityLaunch() {
        // Given
        ActivityScenario.launch(MainActivity::class.java)
        
        // Then
        onView(withId(R.id.welcomeCard))
            .check(matches(isDisplayed()))
        
        onView(withId(R.id.btnGuides))
            .check(matches(isDisplayed()))
            .check(matches(isClickable()))
        
        onView(withId(R.id.btnScripts))
            .check(matches(isDisplayed()))
            .check(matches(isClickable()))
        
        onView(withId(R.id.btnForum))
            .check(matches(isDisplayed()))
            .check(matches(isClickable()))
        
        onView(withId(R.id.btnGitHub))
            .check(matches(isDisplayed()))
            .check(matches(isClickable()))
        
        onView(withId(R.id.btnOffline))
            .check(matches(isDisplayed()))
            .check(matches(isClickable()))
        
        onView(withId(R.id.btnPremium))
            .check(matches(isDisplayed()))
            .check(matches(isClickable()))
        
        onView(withId(R.id.fabHelp))
            .check(matches(isDisplayed()))
            .check(matches(isClickable()))
    }

    @Test
    fun testWelcomeCardAccessibility() {
        // Given
        ActivityScenario.launch(MainActivity::class.java)
        
        // Then
        onView(withId(R.id.welcomeCard))
            .check(matches(isDisplayed()))
            .check(matches(isFocusable()))
    }

    @Test
    fun testButtonsHaveContentDescription() {
        // Given
        ActivityScenario.launch(MainActivity::class.java)
        
        // Then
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
    fun testGuidesButtonClick() {
        // Given
        ActivityScenario.launch(MainActivity::class.java)
        
        // When
        onView(withId(R.id.btnGuides))
            .perform(click())
        
        // Then - This would normally check if GuideActivity is launched
        // For now, we just verify the button is clickable
        onView(withId(R.id.btnGuides))
            .check(matches(isClickable()))
    }

    @Test
    fun testScriptsButtonClick() {
        // Given
        ActivityScenario.launch(MainActivity::class.java)
        
        // When
        onView(withId(R.id.btnScripts))
            .perform(click())
        
        // Then
        onView(withId(R.id.btnScripts))
            .check(matches(isClickable()))
    }

    @Test
    fun testForumButtonClick() {
        // Given
        ActivityScenario.launch(MainActivity::class.java)
        
        // When
        onView(withId(R.id.btnForum))
            .perform(click())
        
        // Then
        onView(withId(R.id.btnForum))
            .check(matches(isClickable()))
    }

    @Test
    fun testHelpFabClick() {
        // Given
        ActivityScenario.launch(MainActivity::class.java)
        
        // When
        onView(withId(R.id.fabHelp))
            .perform(click())
        
        // Then
        onView(withId(R.id.fabHelp))
            .check(matches(isClickable()))
    }
}