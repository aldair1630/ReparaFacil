package com.reparafacil.reparafacil.utils

import android.content.Context
import android.view.View
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityManager
import androidx.core.view.AccessibilityDelegateCompat
import androidx.core.view.ViewCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat

/**
 * Helper class for improving accessibility in the application
 */
object AccessibilityHelper {
    
    /**
     * Check if accessibility services are enabled
     */
    fun isAccessibilityEnabled(context: Context): Boolean {
        val accessibilityManager = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager
        return accessibilityManager.isEnabled
    }
    
    /**
     * Check if TalkBack is enabled
     */
    fun isTalkBackEnabled(context: Context): Boolean {
        val accessibilityManager = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager
        val enabledServices = accessibilityManager.getEnabledAccessibilityServiceList(
            AccessibilityManager.FEEDBACK_SPOKEN
        )
        return enabledServices.isNotEmpty()
    }
    
    /**
     * Set content description for better accessibility
     */
    fun setContentDescription(view: View, description: String) {
        view.contentDescription = description
        ViewCompat.setImportantForAccessibility(view, ViewCompat.IMPORTANT_FOR_ACCESSIBILITY_YES)
    }
    
    /**
     * Set accessibility label for complex views
     */
    fun setAccessibilityLabel(view: View, label: String, hint: String? = null) {
        ViewCompat.setAccessibilityDelegate(view, object : AccessibilityDelegateCompat() {
            override fun onInitializeAccessibilityNodeInfo(
                host: View,
                info: AccessibilityNodeInfoCompat
            ) {
                super.onInitializeAccessibilityNodeInfo(host, info)
                info.text = label
                hint?.let { info.hintText = it }
            }
        })
    }
    
    /**
     * Make view focusable for accessibility
     */
    fun makeFocusable(view: View, description: String) {
        view.isFocusable = true
        view.isFocusableInTouchMode = true
        view.contentDescription = description
        ViewCompat.setImportantForAccessibility(view, ViewCompat.IMPORTANT_FOR_ACCESSIBILITY_YES)
    }
    
    /**
     * Set accessibility action for custom views
     */
    fun setAccessibilityAction(
        view: View,
        actionId: Int,
        actionLabel: String,
        action: () -> Boolean
    ) {
        ViewCompat.replaceAccessibilityAction(
            view,
            AccessibilityNodeInfoCompat.AccessibilityActionCompat(actionId, actionLabel),
            { _, _ -> action() }
        )
    }
    
    /**
     * Announce text for screen readers
     */
    fun announceForAccessibility(view: View, text: String) {
        view.announceForAccessibility(text)
    }
    
    /**
     * Send accessibility event
     */
    fun sendAccessibilityEvent(view: View, eventType: Int, text: String? = null) {
        val event = AccessibilityEvent.obtain(eventType)
        text?.let { event.text.add(it) }
        view.sendAccessibilityEventUnchecked(event)
    }
    
    /**
     * Set up accessibility for card views
     */
    fun setupCardAccessibility(
        cardView: View,
        title: String,
        description: String,
        actionHint: String = "Doble toque para abrir"
    ) {
        val fullDescription = "$title. $description. $actionHint"
        setContentDescription(cardView, fullDescription)
        cardView.isClickable = true
        cardView.isFocusable = true
    }
    
    /**
     * Set up accessibility for buttons with icons
     */
    fun setupIconButtonAccessibility(
        button: View,
        buttonText: String,
        iconDescription: String
    ) {
        val fullDescription = "$iconDescription, $buttonText"
        setContentDescription(button, fullDescription)
    }
    
    /**
     * Set up accessibility for progress indicators
     */
    fun setupProgressAccessibility(
        progressView: View,
        progressText: String,
        isIndeterminate: Boolean = true
    ) {
        val description = if (isIndeterminate) {
            "$progressText en progreso"
        } else {
            progressText
        }
        setContentDescription(progressView, description)
        ViewCompat.setImportantForAccessibility(progressView, ViewCompat.IMPORTANT_FOR_ACCESSIBILITY_YES)
    }
    
    /**
     * Set up accessibility for error states
     */
    fun setupErrorAccessibility(
        errorView: View,
        errorMessage: String,
        hasRetryAction: Boolean = false
    ) {
        val description = if (hasRetryAction) {
            "$errorMessage. Doble toque para reintentar"
        } else {
            errorMessage
        }
        setContentDescription(errorView, description)
        
        // Send accessibility event for errors
        sendAccessibilityEvent(errorView, AccessibilityEvent.TYPE_NOTIFICATION_STATE_CHANGED, errorMessage)
    }
    
    /**
     * Set up accessibility for list items
     */
    fun setupListItemAccessibility(
        itemView: View,
        position: Int,
        totalItems: Int,
        itemTitle: String,
        itemDescription: String? = null
    ) {
        val positionText = "Elemento ${position + 1} de $totalItems"
        val description = buildString {
            append(positionText)
            append(". ")
            append(itemTitle)
            itemDescription?.let {
                append(". ")
                append(it)
            }
            append(". Doble toque para abrir")
        }
        
        setContentDescription(itemView, description)
        itemView.isClickable = true
        itemView.isFocusable = true
    }
    
    /**
     * Set up accessibility for tabs
     */
    fun setupTabAccessibility(
        tabView: View,
        tabTitle: String,
        position: Int,
        totalTabs: Int,
        isSelected: Boolean
    ) {
        val selectedText = if (isSelected) "seleccionada" else "no seleccionada"
        val description = "$tabTitle, pestaña ${position + 1} de $totalTabs, $selectedText"
        setContentDescription(tabView, description)
    }
    
    /**
     * Set up accessibility for floating action buttons
     */
    fun setupFabAccessibility(
        fab: View,
        actionDescription: String
    ) {
        setContentDescription(fab, "$actionDescription. Botón de acción flotante")
        ViewCompat.setImportantForAccessibility(fab, ViewCompat.IMPORTANT_FOR_ACCESSIBILITY_YES)
    }
    
    /**
     * Hide view from accessibility services
     */
    fun hideFromAccessibility(view: View) {
        ViewCompat.setImportantForAccessibility(view, ViewCompat.IMPORTANT_FOR_ACCESSIBILITY_NO)
    }
    
    /**
     * Group views for accessibility
     */
    fun groupViewsForAccessibility(parentView: View, childViews: List<View>) {
        // Hide child views from individual focus
        childViews.forEach { hideFromAccessibility(it) }
        
        // Make parent focusable
        ViewCompat.setImportantForAccessibility(parentView, ViewCompat.IMPORTANT_FOR_ACCESSIBILITY_YES)
    }
}