package com.colorpour.app.ads

import android.app.Activity
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit
import com.colorpour.app.BuildConfig
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.OnUserEarnedRewardListener
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform

object AdsController {
    private const val INTERSTITIAL_MIN_INTERVAL_MS = 3 * 60 * 1000L

    var canRequestAds by mutableStateOf(false)
        private set
    var privacyOptionsRequired by mutableStateOf(false)
        private set

    private var mobileAdsInitialized = false
    private var interstitialAd: InterstitialAd? = null
    private var rewardedAd: RewardedAd? = null
    private var isLoadingInterstitial = false
    private var isLoadingRewarded = false
    fun initialize(activity: Activity) {
        if (!BuildConfig.ADS_ENABLED) return
        val consentInformation = UserMessagingPlatform.getConsentInformation(activity)
        val parameters = ConsentRequestParameters.Builder().build()
        consentInformation.requestConsentInfoUpdate(
            activity,
            parameters,
            {
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) {
                    updateConsentState(activity)
                }
            },
            {
                updateConsentState(activity)
            }
        )
        if (consentInformation.canRequestAds()) updateConsentState(activity)
    }

    fun showPrivacyOptions(activity: Activity) {
        if (!BuildConfig.ADS_ENABLED || !privacyOptionsRequired) return
        UserMessagingPlatform.showPrivacyOptionsForm(activity) {
            updateConsentState(activity)
        }
    }

    fun onNaturalBreak(activity: Activity) {
        if (!BuildConfig.ADS_ENABLED || !canRequestAds) return
        val preferences = activity.getSharedPreferences("colorpour_ads", Context.MODE_PRIVATE)
        val now = System.currentTimeMillis()
        val lastShown = preferences.getLong("last_interstitial_at", 0L)
        if (now - lastShown < INTERSTITIAL_MIN_INTERVAL_MS) return
        val ad = interstitialAd ?: run {
            loadInterstitial(activity.applicationContext)
            return
        }
        interstitialAd = null
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                preferences.edit { putLong("last_interstitial_at", System.currentTimeMillis()) }
                loadInterstitial(activity.applicationContext)
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                loadInterstitial(activity.applicationContext)
            }
        }
        ad.show(activity)
    }

    fun showRewarded(activity: Activity, onReward: () -> Unit, onUnavailable: () -> Unit) {
        if (!BuildConfig.ADS_ENABLED) {
            onReward()
            return
        }
        if (!canRequestAds) {
            loadRewarded(activity.applicationContext)
            onUnavailable()
            return
        }
        val ad = rewardedAd
        if (ad == null) {
            loadRewarded(activity.applicationContext)
            onUnavailable()
            return
        }
        rewardedAd = null
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                loadRewarded(activity.applicationContext)
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                loadRewarded(activity.applicationContext)
            }
        }
        ad.show(activity, OnUserEarnedRewardListener { onReward() })
    }

    private fun updateConsentState(context: Context) {
        val consentInformation = UserMessagingPlatform.getConsentInformation(context)
        canRequestAds = consentInformation.canRequestAds()
        privacyOptionsRequired = consentInformation.privacyOptionsRequirementStatus ==
            ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
        if (canRequestAds) initializeMobileAds(context.applicationContext)
    }

    @Synchronized
    private fun initializeMobileAds(context: Context) {
        if (mobileAdsInitialized) return
        mobileAdsInitialized = true
        MobileAds.initialize(context.applicationContext) {
            loadInterstitial(context.applicationContext)
            loadRewarded(context.applicationContext)
        }
    }

    @Synchronized
    private fun loadInterstitial(context: Context) {
        if (!BuildConfig.ADS_ENABLED || !canRequestAds || isLoadingInterstitial || interstitialAd != null) return
        isLoadingInterstitial = true
        InterstitialAd.load(
            context,
            BuildConfig.ADMOB_INTERSTITIAL_ID,
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    isLoadingInterstitial = false
                    interstitialAd = ad
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    isLoadingInterstitial = false
                    interstitialAd = null
                }
            }
        )
    }

    @Synchronized
    private fun loadRewarded(context: Context) {
        if (!BuildConfig.ADS_ENABLED || !canRequestAds || isLoadingRewarded || rewardedAd != null) return
        isLoadingRewarded = true
        RewardedAd.load(
            context,
            BuildConfig.ADMOB_REWARDED_ID,
            AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    isLoadingRewarded = false
                    rewardedAd = ad
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    isLoadingRewarded = false
                    rewardedAd = null
                }
            }
        )
    }
}
