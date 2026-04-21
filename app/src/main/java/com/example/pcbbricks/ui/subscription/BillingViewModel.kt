package com.example.pcbbricks.ui.subscription

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.android.billingclient.api.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class BillingViewModel : ViewModel(), PurchasesUpdatedListener {

    private var billingClient: BillingClient? = null
    
    private val _billingStatus = MutableStateFlow<String>("")
    val billingStatus = _billingStatus.asStateFlow()

    private val _isSubscribed = MutableStateFlow(false)
    val isSubscribed = _isSubscribed.asStateFlow()

    fun initializeBillingClient(context: Context) {
        billingClient = BillingClient.newBuilder(context)
            .setListener(this)
            .enablePendingPurchases()
            .build()

        billingClient?.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    _billingStatus.value = "Billing Ready"
                    querySubscriptions()
                } else {
                    _billingStatus.value = "Billing Error (Setup): ${billingResult.debugMessage} (Code: ${billingResult.responseCode})"
                }
            }

            override fun onBillingServiceDisconnected() {
                _billingStatus.value = "Billing Service Disconnected"
            }
        })
    }

    private fun querySubscriptions() {
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()

        billingClient?.queryPurchasesAsync(params) { billingResult, purchases ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                var found = false
                for (purchase in purchases) {
                    if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
                        _isSubscribed.value = true
                        found = true
                    }
                }
                if (!found) _isSubscribed.value = false
            } else {
                _billingStatus.value = "Query Purchases Failed: ${billingResult.debugMessage}"
            }
        }
    }

    fun startSubscriptionFlow(activity: Activity, productId: String) {
        val productList = listOf(
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(productId)
                .setProductType(BillingClient.ProductType.SUBS)
                .build()
        )

        val params = QueryProductDetailsParams.newBuilder().setProductList(productList).build()

        _billingStatus.value = "Searching for product: $productId..."
        billingClient?.queryProductDetailsAsync(params) { billingResult, productDetailsList ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                val productDetails = productDetailsList.firstOrNull()
                if (productDetails != null) {
                    _billingStatus.value = "Product found! Launching Google Play..."
                    val offerToken = productDetails.subscriptionOfferDetails?.firstOrNull()?.offerToken ?: ""
                    
                    val billingFlowParams = BillingFlowParams.newBuilder()
                        .setProductDetailsParamsList(
                            listOf(
                                BillingFlowParams.ProductDetailsParams.newBuilder()
                                    .setProductDetails(productDetails)
                                    .setOfferToken(offerToken)
                                    .build()
                            )
                        )
                        .build()

                    val result = billingClient?.launchBillingFlow(activity, billingFlowParams)
                    if (result?.responseCode != BillingClient.BillingResponseCode.OK) {
                        _billingStatus.value = "Flow Error: ${result?.debugMessage}"
                    }
                } else {
                    _billingStatus.value = "Error: Product '$productId' not found in Play Console. Check ID."
                }
            } else {
                _billingStatus.value = "Query Error: ${billingResult.debugMessage} (Code: ${billingResult.responseCode})"
            }
        }
    }

    override fun onPurchasesUpdated(billingResult: BillingResult, purchases: List<Purchase>?) {
        if (billingResult.responseCode == BillingClient.BillingResponseCode.OK && purchases != null) {
            for (purchase in purchases) {
                handlePurchase(purchase)
            }
        } else if (billingResult.responseCode == BillingClient.BillingResponseCode.USER_CANCELED) {
            _billingStatus.value = "Purchase Canceled"
        } else {
            _billingStatus.value = "Purchase Error: ${billingResult.debugMessage}"
        }
    }

    private fun handlePurchase(purchase: Purchase) {
        if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
            if (!purchase.isAcknowledged) {
                val acknowledgePurchaseParams = AcknowledgePurchaseParams.newBuilder()
                    .setPurchaseToken(purchase.purchaseToken)
                    .build()

                billingClient?.acknowledgePurchase(acknowledgePurchaseParams) { billingResult ->
                    if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                        _isSubscribed.value = true
                        _billingStatus.value = "Subscription Successful!"
                        // TODO: Call backend API to update status
                    }
                }
            }
        }
    }

    fun openPlayStore(context: Context) {
        val packageName = context.packageName
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$packageName")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=$packageName")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    override fun onCleared() {
        super.onCleared()
        billingClient?.endConnection()
    }
}
