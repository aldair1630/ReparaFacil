package com.reparafacil.reparafacil.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.*
import com.reparafacil.reparafacil.config.FirebaseConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

class BillingManager private constructor(
    private val context: Context
) : PurchasesUpdatedListener, BillingClientStateListener {
    
    companion object {
        @Volatile
        private var INSTANCE: BillingManager? = null
        
        fun getInstance(context: Context): BillingManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: BillingManager(context.applicationContext).also { INSTANCE = it }
            }
        }
        
        // Product IDs
        const val PREMIUM_MONTHLY = "premium_monthly"
        const val PREMIUM_YEARLY = "premium_yearly"
        const val REMOVE_ADS = "remove_ads"
        const val ADVANCED_GUIDES = "advanced_guides"
    }
    
    private var billingClient: BillingClient = BillingClient.newBuilder(context)
        .setListener(this)
        .enablePendingPurchases()
        .build()
    
    private val _connectionState = MutableStateFlow(BillingConnectionState.DISCONNECTED)
    val connectionState: StateFlow<BillingConnectionState> = _connectionState.asStateFlow()
    
    private val _purchaseState = MutableStateFlow<PurchaseState>(PurchaseState.Idle)
    val purchaseState: StateFlow<PurchaseState> = _purchaseState.asStateFlow()
    
    private val _availableProducts = MutableStateFlow<List<ProductDetails>>(emptyList())
    val availableProducts: StateFlow<List<ProductDetails>> = _availableProducts.asStateFlow()
    
    private val _ownedPurchases = MutableStateFlow<List<Purchase>>(emptyList())
    val ownedPurchases: StateFlow<List<Purchase>> = _ownedPurchases.asStateFlow()
    
    init {
        startConnection()
    }
    
    private fun startConnection() {
        _connectionState.value = BillingConnectionState.CONNECTING
        billingClient.startConnection(this)
    }
    
    override fun onBillingSetupFinished(billingResult: BillingResult) {
        if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
            _connectionState.value = BillingConnectionState.CONNECTED
            FirebaseConfig.logEvent("billing_setup_success")
            
            // Query available products and existing purchases
            queryProducts()
            queryPurchases()
        } else {
            _connectionState.value = BillingConnectionState.ERROR
            FirebaseConfig.logEvent("billing_setup_failed", mapOf(
                "response_code" to billingResult.responseCode,
                "debug_message" to billingResult.debugMessage
            ))
        }
    }
    
    override fun onBillingServiceDisconnected() {
        _connectionState.value = BillingConnectionState.DISCONNECTED
        FirebaseConfig.logEvent("billing_service_disconnected")
    }
    
    private suspend fun queryProducts() {
        withContext(Dispatchers.IO) {
            val productList = listOf(
                QueryProductDetailsParams.Product.newBuilder()
                    .setProductId(PREMIUM_MONTHLY)
                    .setProductType(BillingClient.ProductType.SUBS)
                    .build(),
                QueryProductDetailsParams.Product.newBuilder()
                    .setProductId(PREMIUM_YEARLY)
                    .setProductType(BillingClient.ProductType.SUBS)
                    .build(),
                QueryProductDetailsParams.Product.newBuilder()
                    .setProductId(REMOVE_ADS)
                    .setProductType(BillingClient.ProductType.INAPP)
                    .build(),
                QueryProductDetailsParams.Product.newBuilder()
                    .setProductId(ADVANCED_GUIDES)
                    .setProductType(BillingClient.ProductType.INAPP)
                    .build()
            )
            
            val params = QueryProductDetailsParams.newBuilder()
                .setProductList(productList)
                .build()
            
            billingClient.queryProductDetailsAsync(params) { billingResult, productDetailsList ->
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    _availableProducts.value = productDetailsList
                    FirebaseConfig.logEvent("products_queried_success", mapOf(
                        "product_count" to productDetailsList.size
                    ))
                } else {
                    FirebaseConfig.logEvent("products_query_failed", mapOf(
                        "response_code" to billingResult.responseCode
                    ))
                }
            }
        }
    }
    
    private suspend fun queryPurchases() {
        withContext(Dispatchers.IO) {
            // Query subscriptions
            val subsResult = billingClient.queryPurchasesAsync(
                QueryPurchasesParams.newBuilder()
                    .setProductType(BillingClient.ProductType.SUBS)
                    .build()
            )
            
            // Query in-app purchases
            val inAppResult = billingClient.queryPurchasesAsync(
                QueryPurchasesParams.newBuilder()
                    .setProductType(BillingClient.ProductType.INAPP)
                    .build()
            )
            
            val allPurchases = mutableListOf<Purchase>()
            
            if (subsResult.billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                allPurchases.addAll(subsResult.purchasesList)
            }
            
            if (inAppResult.billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                allPurchases.addAll(inAppResult.purchasesList)
            }
            
            _ownedPurchases.value = allPurchases
            
            // Acknowledge unacknowledged purchases
            allPurchases.forEach { purchase ->
                if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED && !purchase.isAcknowledged) {
                    acknowledgePurchase(purchase)
                }
            }
        }
    }
    
    fun launchBillingFlow(activity: Activity, productDetails: ProductDetails) {
        if (_connectionState.value != BillingConnectionState.CONNECTED) {
            _purchaseState.value = PurchaseState.Error("Billing service not connected")
            return
        }
        
        val productDetailsParamsList = listOf(
            BillingFlowParams.ProductDetailsParams.newBuilder()
                .setProductDetails(productDetails)
                .build()
        )
        
        val billingFlowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(productDetailsParamsList)
            .build()
        
        _purchaseState.value = PurchaseState.Purchasing
        
        val billingResult = billingClient.launchBillingFlow(activity, billingFlowParams)
        
        if (billingResult.responseCode != BillingClient.BillingResponseCode.OK) {
            _purchaseState.value = PurchaseState.Error("Failed to launch billing flow")
            FirebaseConfig.logEvent("billing_flow_launch_failed", mapOf(
                "response_code" to billingResult.responseCode,
                "product_id" to productDetails.productId
            ))
        }
    }
    
    override fun onPurchasesUpdated(billingResult: BillingResult, purchases: MutableList<Purchase>?) {
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                purchases?.forEach { purchase ->
                    handlePurchase(purchase)
                }
                _purchaseState.value = PurchaseState.Success
                FirebaseConfig.logEvent("purchase_success", mapOf(
                    "purchase_count" to (purchases?.size ?: 0)
                ))
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _purchaseState.value = PurchaseState.Cancelled
                FirebaseConfig.logEvent("purchase_cancelled")
            }
            else -> {
                _purchaseState.value = PurchaseState.Error("Purchase failed")
                FirebaseConfig.logEvent("purchase_failed", mapOf(
                    "response_code" to billingResult.responseCode
                ))
            }
        }
    }
    
    private fun handlePurchase(purchase: Purchase) {
        if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
            // Verify purchase on server if needed
            // For now, just acknowledge the purchase
            acknowledgePurchase(purchase)
            
            // Update owned purchases
            val currentPurchases = _ownedPurchases.value.toMutableList()
            if (!currentPurchases.any { it.orderId == purchase.orderId }) {
                currentPurchases.add(purchase)
                _ownedPurchases.value = currentPurchases
            }
        }
    }
    
    private fun acknowledgePurchase(purchase: Purchase) {
        val acknowledgePurchaseParams = AcknowledgePurchaseParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken)
            .build()
        
        billingClient.acknowledgePurchase(acknowledgePurchaseParams) { billingResult ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                FirebaseConfig.logEvent("purchase_acknowledged", mapOf(
                    "product_ids" to purchase.products.joinToString(",")
                ))
            }
        }
    }
    
    // Utility methods
    fun isPremiumUser(): Boolean {
        return _ownedPurchases.value.any { purchase ->
            purchase.products.contains(PREMIUM_MONTHLY) || 
            purchase.products.contains(PREMIUM_YEARLY)
        }
    }
    
    fun hasRemovedAds(): Boolean {
        return _ownedPurchases.value.any { purchase ->
            purchase.products.contains(REMOVE_ADS)
        } || isPremiumUser()
    }
    
    fun hasAdvancedGuides(): Boolean {
        return _ownedPurchases.value.any { purchase ->
            purchase.products.contains(ADVANCED_GUIDES)
        } || isPremiumUser()
    }
    
    fun getProductDetails(productId: String): ProductDetails? {
        return _availableProducts.value.find { it.productId == productId }
    }
    
    fun disconnect() {
        billingClient.endConnection()
        _connectionState.value = BillingConnectionState.DISCONNECTED
    }
}

enum class BillingConnectionState {
    DISCONNECTED,
    CONNECTING,
    CONNECTED,
    ERROR
}

sealed class PurchaseState {
    object Idle : PurchaseState()
    object Purchasing : PurchaseState()
    object Success : PurchaseState()
    object Cancelled : PurchaseState()
    data class Error(val message: String) : PurchaseState()
}