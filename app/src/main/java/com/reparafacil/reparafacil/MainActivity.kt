package com.reparafacil.reparafacil

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.reparafacil.reparafacil.databinding.ActivityMainBinding
import com.reparafacil.reparafacil.services.FirebaseConfig
import com.reparafacil.reparafacil.services.BillingManager
import com.reparafacil.reparafacil.services.AdManager
import com.reparafacil.reparafacil.utils.AnimationHelper
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var billingManager: BillingManager
    private lateinit var adManager: AdManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize Firebase
        FirebaseConfig.initialize(this)
        
        // Initialize services
        billingManager = BillingManager(this)
        adManager = AdManager(this)
        
        // Setup UI
        setupClickListeners()
        setupAds()
        setupAnimations()
        
        // Log app start event
        FirebaseConfig.logEvent("app_started")
    }

    private fun setupAnimations() {
        // Animate welcome card
        AnimationHelper.fadeIn(binding.welcomeCard, AnimationHelper.DURATION_MEDIUM)
        
        // Staggered animation for feature buttons
        val featureButtons = listOf(
            binding.btnGuides,
            binding.btnScripts,
            binding.btnForum,
            binding.btnGitHub,
            binding.btnOffline,
            binding.btnPremium
        )
        AnimationHelper.staggeredFadeIn(featureButtons, delayBetween = 100L)
        
        // Bounce in animation for FAB
        AnimationHelper.bounceIn(binding.fabHelp, AnimationHelper.DURATION_LONG)
    }

    private fun setupClickListeners() {
        binding.btnGuides.setOnClickListener {
            AnimationHelper.scaleButton(it)
            FirebaseConfig.logEvent("guides_clicked")
            startActivity(Intent(this, GuideActivity::class.java))
        }

        binding.btnScripts.setOnClickListener {
            AnimationHelper.scaleButton(it)
            FirebaseConfig.logEvent("scripts_clicked")
            startActivity(Intent(this, ScriptActivity::class.java))
        }

        binding.btnForum.setOnClickListener {
            AnimationHelper.scaleButton(it)
            FirebaseConfig.logEvent("forum_clicked")
            startActivity(Intent(this, ForumActivity::class.java))
        }

        binding.btnGitHub.setOnClickListener {
            AnimationHelper.scaleButton(it)
            FirebaseConfig.logEvent("github_clicked")
            startActivity(Intent(this, GitHubActivity::class.java))
        }

        binding.btnOffline.setOnClickListener {
            AnimationHelper.scaleButton(it)
            FirebaseConfig.logEvent("offline_clicked")
            startActivity(Intent(this, OfflineActivity::class.java))
        }

        binding.btnPremium.setOnClickListener {
            AnimationHelper.pulse(it, 1.1f)
            FirebaseConfig.logEvent("premium_clicked")
            launchPremiumPurchase()
        }
        
        binding.fabHelp.setOnClickListener {
            AnimationHelper.scaleButton(it, 1.1f)
            FirebaseConfig.logEvent("help_clicked")
            // Show help dialog or navigate to help activity
        }
    }

    private fun setupAds() {
        // Setup banner ad if user hasn't removed ads
        if (!billingManager.hasRemovedAds()) {
            val bannerAd = adManager.createBannerAd()
            binding.adContainer.addView(bannerAd)
            adManager.loadBannerAd(bannerAd)
        }
    }

    private fun launchPremiumPurchase() {
        lifecycleScope.launch {
            val productDetails = billingManager.getProductDetails(BillingManager.PREMIUM_MONTHLY)
            productDetails?.let {
                billingManager.launchBillingFlow(this@MainActivity, it)
            }
        }
    }
    
    override fun onResume() {
        super.onResume()
        // Preload ads when returning to main activity
        adManager.preloadAds()
    }
    
    override fun onDestroy() {
        super.onDestroy()
        billingManager.disconnect()
    }
}
