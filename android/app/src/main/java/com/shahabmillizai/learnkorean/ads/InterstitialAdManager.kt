
package com.shahabmillizai.learnkorean.ads

import android.app.Activity
import android.content.Context
import android.util.Log

import com.yandex.mobile.ads.common.AdError
import com.yandex.mobile.ads.common.AdRequest
import com.yandex.mobile.ads.common.AdRequestError
import com.yandex.mobile.ads.common.ImpressionData
import com.yandex.mobile.ads.interstitial.InterstitialAd
import com.yandex.mobile.ads.interstitial.InterstitialAdEventListener
import com.yandex.mobile.ads.interstitial.InterstitialAdLoadListener
import com.yandex.mobile.ads.interstitial.InterstitialAdLoader

class InterstitialAdManager(context: Context) {

    private val appContext = context.applicationContext

    private var interstitialAdLoader: InterstitialAdLoader? = null
    private var interstitialAd: InterstitialAd? = null

    private var isLoading = false
    private var completedLessonCount = 0
    private var destroyed = false

    private val lessonThreshold = 3

    fun loadAd() {

        if (
            destroyed ||
            !AdConfig.yandexSdkReady ||
            isLoading ||
            interstitialAd != null
        ) return

        isLoading = true

        try {

            if (interstitialAdLoader == null) {
                interstitialAdLoader =
                    InterstitialAdLoader(appContext)
            }

            val request = AdRequest.Builder(
                AdConfig.interstitialId()
            ).build()

            interstitialAdLoader?.loadAd(
                request,
                object : InterstitialAdLoadListener {

                    override fun onAdLoaded(
                        ad: InterstitialAd
                    ) {
                        isLoading = false

                        if (destroyed) {
                            ad.setAdEventListener(null)
                            return
                        }

                        interstitialAd = ad

                        Log.i(
                            AdConfig.TAG,
                            "Yandex interstitial loaded"
                        )
                    }

                    override fun onAdFailedToLoad(
                        error: AdRequestError
                    ) {
                        isLoading = false
                        interstitialAd = null

                        Log.e(
                            AdConfig.TAG,
                            "Yandex interstitial failed: $error"
                        )
                    }
                }
            )

        } catch (exception: Exception) {

            isLoading = false

            Log.e(
                AdConfig.TAG,
                "Interstitial loading exception",
                exception
            )
        }
    }

    fun showIfAllowed(
        activity: Activity,
        isQuizActive: Boolean,
        onDismissed: () -> Unit
    ) {

        if (
            destroyed ||
            isQuizActive ||
            activity.isFinishing ||
            activity.isDestroyed
        ) {
            onDismissed()
            return
        }

        completedLessonCount++

        if (completedLessonCount < lessonThreshold) {
            onDismissed()
            return
        }

        val ad = interstitialAd

        if (ad == null) {
            loadAd()
            onDismissed()
            return
        }

        interstitialAd = null

        var finished = false

        fun finish() {
            if (finished) return

            finished = true
            completedLessonCount = 0

            ad.setAdEventListener(null)

            loadAd()
            onDismissed()
        }

        ad.setAdEventListener(
            object : InterstitialAdEventListener {

                override fun onAdShown() {
                    Log.i(
                        AdConfig.TAG,
                        "Yandex interstitial displayed"
                    )
                }

                override fun onAdFailedToShow(
                    adError: AdError
                ) {
                    Log.e(
                        AdConfig.TAG,
                        "Interstitial display failed: $adError"
                    )
                    finish()
                }

                override fun onAdDismissed() {
                    Log.i(
                        AdConfig.TAG,
                        "Yandex interstitial dismissed"
                    )
                    finish()
                }

                override fun onAdClicked() {
                    Log.d(
                        AdConfig.TAG,
                        "Yandex interstitial clicked"
                    )
                }

                override fun onAdImpression(
                    impressionData: ImpressionData?
                ) {
                    Log.d(
                        AdConfig.TAG,
                        "Yandex interstitial impression"
                    )
                }
            }
        )

        try {
            ad.show(activity)
        } catch (exception: Exception) {

            Log.e(
                AdConfig.TAG,
                "Interstitial show exception",
                exception
            )

            finish()
        }
    }

    fun destroy() {

        if (destroyed) return

        destroyed = true
        isLoading = false

        interstitialAd?.setAdEventListener(null)
        interstitialAd = null

        interstitialAdLoader = null
    }
}
