package com.reparafacil.reparafacil

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.ads.MobileAds
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.google.firebase.FirebaseApp
import com.reparafacil.reparafacil.databinding.ActivityMainBinding
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdView

class MainActivity : AppCompatActivity(), PurchasesUpdatedListener {

    private lateinit var binding: ActivityMainBinding
    private lateinit var billingClient: BillingClient

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseApp.initializeApp(this)
        MobileAds.initialize(this) {}

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupBillingClient()
        setupClickListeners()
    }

    private fun setupBillingClient() {
        billingClient = BillingClient.newBuilder(this)
            .setListener(this)
            .enablePendingPurchases(true)
            .build()

        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: com.android.billingclient.api.BillingResult) {
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    // Billing client ready
                }
            }
            override fun onBillingServiceDisconnected() {
                // Try to restart connection
            }
        })
    }

    private fun setupClickListeners() {
        binding.btnGuides.setOnClickListener {
            startActivity(Intent(this, GuideActivity::class.java))
        }

        binding.btnScripts.setOnClickListener {
            startActivity(Intent(this, ScriptActivity::class.java))
        }

        binding.btnForum.setOnClickListener {
            startActivity(Intent(this, ForumActivity::class.java))
        }

        binding.btnGitHub.setOnClickListener {
            startActivity(Intent(this, GitHubActivity::class.java))
        }

        binding.btnOffline.setOnClickListener {
            startActivity(Intent(this, OfflineActivity::class.java))
        }

        binding.btnPremium.setOnClickListener {
            launchPremiumPurchase()
        }
    }

    private fun launchPremiumPurchase() {
        val skuList = listOf("premium_monthly") // Placeholder SKU
        val params = BillingFlowParams.newBuilder()
            .setSkuDetailsParamsList(skuList.map { /* build params */ })
            .build()
        billingClient.launchBillingFlow(this, params)
    }

    override fun onPurchasesUpdated(billingResult: com.android.billingclient.api.BillingResult, purchases: MutableList<Purchase>?) {
        // Handle purchase updates
        if (billingResult.responseCode == BillingClient.BillingResponseCode.OK && purchases != null) {
            for (purchase in purchases) {
                // Acknowledge or consume purchase
            }
        }
    }
}
