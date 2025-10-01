package com.reparafacil.reparafacil.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.gms.ads.*
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.reparafacil.reparafacil.billing.BillingManager
import com.reparafacil.reparafacil.config.FirebaseConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AdManager private constructor(
    private val context: Context,
    private val billingManager: BillingManager
) {
    
    companion object {
        @Volatile
        private var INSTANCE: AdManager? = null
        
        fun getInstance(context: Context, billingManager: BillingManager): AdManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: AdManager(context.applicationContext, billingManager).also { INSTANCE = it }
            }
        }
        
        private const val TAG = "AdManager"
        
        // Test Ad Unit IDs - Replace with real ones in production
        const val BANNER_AD_UNIT_ID = "ca-app-pub-3940256099942544/6300978111"
        const val INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-3940256099942544/1033173712"
        const val REWARDED_AD_UNIT_ID = "ca-app-pub-3940256099942544/5224354917"
    }
    
    private var interstitialAd: InterstitialAd? = null
    private var rewardedAd: RewardedAd? = null
    
    private val _adLoadingState = MutableStateFlow<AdLoadingState>(AdLoadingState.Idle)
    val adLoadingState: StateFlow<AdLoadingState> = _adLoadingState.asStateFlow()
    
    private val _rewardedAdState = MutableStateFlow<RewardedAdState>(RewardedAdState.NotLoaded)
    val rewardedAdState: StateFlow<RewardedAdState> = _rewardedAdState.asStateFlow()
    
    init {
        initializeAds()
    }
    
    private fun initializeAds() {
        MobileAds.initialize(context) { initializationStatus ->
            val statusMap = initializationStatus.adapterStatusMap
            for (adapterClass in statusMap.keys) {
                val status = statusMap[adapterClass]
                Log.d(TAG, "Adapter name: $adapterClass, Description: ${status?.description}, Latency: ${status?.latency}")
            }
            
            FirebaseConfig.logEvent("ads_initialized", mapOf(
                "adapter_count" to statusMap.size
            ))
            
            // Pre-load ads
            loadInterstitialAd()
            loadRewardedAd()
        }
    }
    
    fun createBannerAd(): AdView {
        val adView = AdView(context)
        adView.adUnitId = BANNER_AD_UNIT_ID
        adView.setAdSize(AdSize.BANNER)
        
        adView.adListener = object : AdListener() {
            override fun onAdClicked() {
                FirebaseConfig.logEvent("banner_ad_clicked")
            }
            
            override fun onAdClosed() {
                FirebaseConfig.logEvent("banner_ad_closed")
            }
            
            override fun onAdFailedToLoad(adError: LoadAdError) {
                FirebaseConfig.logEvent("banner_ad_failed", mapOf(
                    "error_code" to adError.code,
                    "error_message" to adError.message
                ))
            }
            
            override fun onAdImpression() {
                FirebaseConfig.logEvent("banner_ad_impression")
            }
            
            override fun onAdLoaded() {
                FirebaseConfig.logEvent("banner_ad_loaded")
            }
            
            override fun onAdOpened() {
                FirebaseConfig.logEvent("banner_ad_opened")
            }
        }
        
        return adView
    }
    
    fun loadBannerAd(adView: AdView) {
        if (shouldShowAds()) {
            val adRequest = AdRequest.Builder().build()
            adView.loadAd(adRequest)
        }
    }
    
    private fun loadInterstitialAd() {
        if (!shouldShowAds()) return
        
        _adLoadingState.value = AdLoadingState.Loading
        
        val adRequest = AdRequest.Builder().build()
        
        InterstitialAd.load(
            context,
            INTERSTITIAL_AD_UNIT_ID,
            adRequest,
            object : InterstitialAdLoadCallback() {
                override fun onAdFailedToLoad(adError: LoadAdError) {
                    Log.d(TAG, "Interstitial ad failed to load: ${adError.message}")
                    interstitialAd = null
                    _adLoadingState.value = AdLoadingState.Error(adError.message)
                    
                    FirebaseConfig.logEvent("interstitial_ad_load_failed", mapOf(
                        "error_code" to adError.code,
                        "error_message" to adError.message
                    ))
                }
                
                override fun onAdLoaded(ad: InterstitialAd) {
                    Log.d(TAG, "Interstitial ad loaded")
                    interstitialAd = ad
                    _adLoadingState.value = AdLoadingState.Loaded
                    
                    FirebaseConfig.logEvent("interstitial_ad_loaded")
                    
                    ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                        override fun onAdClicked() {
                            FirebaseConfig.logEvent("interstitial_ad_clicked")
                        }
                        
                        override fun onAdDismissedFullScreenContent() {
                            Log.d(TAG, "Interstitial ad dismissed")
                            interstitialAd = null
                            FirebaseConfig.logEvent("interstitial_ad_dismissed")
                            // Load next ad
                            loadInterstitialAd()
                        }
                        
                        override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                            Log.d(TAG, "Interstitial ad failed to show: ${adError.message}")
                            interstitialAd = null
                            FirebaseConfig.logEvent("interstitial_ad_show_failed", mapOf(
                                "error_code" to adError.code,
                                "error_message" to adError.message
                            ))
                        }
                        
                        override fun onAdImpression() {
                            FirebaseConfig.logEvent("interstitial_ad_impression")
                        }
                        
                        override fun onAdShowedFullScreenContent() {
                            Log.d(TAG, "Interstitial ad showed")
                            FirebaseConfig.logEvent("interstitial_ad_showed")
                        }
                    }
                }
            }
        )
    }
    
    fun showInterstitialAd(activity: Activity, onAdClosed: (() -> Unit)? = null) {
        if (!shouldShowAds()) {
            onAdClosed?.invoke()
            return
        }
        
        interstitialAd?.let { ad ->
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    interstitialAd = null
                    onAdClosed?.invoke()
                    loadInterstitialAd()
                }
                
                override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                    interstitialAd = null
                    onAdClosed?.invoke()
                }
            }
            ad.show(activity)
        } ?: run {
            onAdClosed?.invoke()
            loadInterstitialAd()
        }
    }
    
    private fun loadRewardedAd() {
        if (!shouldShowAds()) return
        
        _rewardedAdState.value = RewardedAdState.Loading
        
        val adRequest = AdRequest.Builder().build()
        
        RewardedAd.load(
            context,
            REWARDED_AD_UNIT_ID,
            adRequest,
            object : RewardedAdLoadCallback() {
                override fun onAdFailedToLoad(adError: LoadAdError) {
                    Log.d(TAG, "Rewarded ad failed to load: ${adError.message}")
                    rewardedAd = null
                    _rewardedAdState.value = RewardedAdState.Error(adError.message)
                    
                    FirebaseConfig.logEvent("rewarded_ad_load_failed", mapOf(
                        "error_code" to adError.code,
                        "error_message" to adError.message
                    ))
                }
                
                override fun onAdLoaded(ad: RewardedAd) {
                    Log.d(TAG, "Rewarded ad loaded")
                    rewardedAd = ad
                    _rewardedAdState.value = RewardedAdState.Loaded
                    
                    FirebaseConfig.logEvent("rewarded_ad_loaded")
                }
            }
        )
    }
    
    fun showRewardedAd(
        activity: Activity,
        onUserEarnedReward: (RewardItem) -> Unit,
        onAdClosed: (() -> Unit)? = null
    ) {
        rewardedAd?.let { ad ->
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdClicked() {
                    FirebaseConfig.logEvent("rewarded_ad_clicked")
                }
                
                override fun onAdDismissedFullScreenContent() {
                    Log.d(TAG, "Rewarded ad dismissed")
                    rewardedAd = null
                    _rewardedAdState.value = RewardedAdState.NotLoaded
                    onAdClosed?.invoke()
                    loadRewardedAd()
                }
                
                override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                    Log.d(TAG, "Rewarded ad failed to show: ${adError.message}")
                    rewardedAd = null
                    _rewardedAdState.value = RewardedAdState.Error(adError.message)
                    onAdClosed?.invoke()
                }
                
                override fun onAdImpression() {
                    FirebaseConfig.logEvent("rewarded_ad_impression")
                }
                
                override fun onAdShowedFullScreenContent() {
                    Log.d(TAG, "Rewarded ad showed")
                    FirebaseConfig.logEvent("rewarded_ad_showed")
                }
            }
            
            ad.show(activity) { rewardItem ->
                Log.d(TAG, "User earned reward: ${rewardItem.amount} ${rewardItem.type}")
                FirebaseConfig.logEvent("rewarded_ad_reward_earned", mapOf(
                    "reward_type" to rewardItem.type,
                    "reward_amount" to rewardItem.amount
                ))
                onUserEarnedReward(rewardItem)
            }
        } ?: run {
            Log.d(TAG, "Rewarded ad not ready")
            onAdClosed?.invoke()
        }
    }
    
    fun isInterstitialAdReady(): Boolean {
        return interstitialAd != null && shouldShowAds()
    }
    
    fun isRewardedAdReady(): Boolean {
        return rewardedAd != null && shouldShowAds()
    }
    
    private fun shouldShowAds(): Boolean {
        return !billingManager.hasRemovedAds()
    }
    
    fun preloadAds() {
        if (shouldShowAds()) {
            loadInterstitialAd()
            loadRewardedAd()
        }
    }
}

sealed class AdLoadingState {
    object Idle : AdLoadingState()
    object Loading : AdLoadingState()
    object Loaded : AdLoadingState()
    data class Error(val message: String) : AdLoadingState()
}

sealed class RewardedAdState {
    object NotLoaded : RewardedAdState()
    object Loading : RewardedAdState()
    object Loaded : RewardedAdState()
    data class Error(val message: String) : RewardedAdState()
}