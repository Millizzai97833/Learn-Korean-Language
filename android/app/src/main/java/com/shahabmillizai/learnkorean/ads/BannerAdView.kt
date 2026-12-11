
package com.shahabmillizai.learnkorean.ads

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

import com.yandex.mobile.ads.banner.BannerAdEventListener
import com.yandex.mobile.ads.banner.BannerAdSize
import com.yandex.mobile.ads.banner.BannerAdView as YandexBannerAdView
import com.yandex.mobile.ads.common.AdRequest
import com.yandex.mobile.ads.common.AdRequestError
import com.yandex.mobile.ads.common.ImpressionData

enum class StartIoBannerSize {
    STANDARD,
    LARGE_MREC
}

private tailrec fun Context.findActivity(): Activity? {
    return when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }
}

@Composable
fun BannerAdView(
    modifier: Modifier = Modifier,
    bannerSize: StartIoBannerSize =
        StartIoBannerSize.STANDARD
) {
    if (!AdConfig.yandexSdkReady) return

    val context = LocalContext.current

    val activity = remember(context) {
        context.findActivity()
    } ?: return

    val density =
        context.resources.displayMetrics.density

    val widthDp = (
        context.resources.displayMetrics.widthPixels /
            density
        ).toInt()

    val adSize = remember(activity, widthDp) {
        BannerAdSize.sticky(activity, widthDp)
    }

    val banner = remember(activity, adSize, bannerSize) {
        YandexBannerAdView(activity).apply {

            setAdSize(adSize)

            setBannerAdEventListener(
                object : BannerAdEventListener {

                    override fun onAdLoaded() {
                        Log.i(
                            AdConfig.TAG,
                            "Yandex banner loaded"
                        )
                    }

                    override fun onAdFailedToLoad(
                        adRequestError: AdRequestError
                    ) {
                        Log.e(
                            AdConfig.TAG,
                            "Yandex banner failed: $adRequestError"
                        )
                    }

                    override fun onAdClicked() {
                        Log.d(
                            AdConfig.TAG,
                            "Yandex banner clicked"
                        )
                    }

                    override fun onImpression(
                        impressionData: ImpressionData?
                    ) {
                        Log.d(
                            AdConfig.TAG,
                            "Yandex banner impression"
                        )
                    }
                }
            )

            loadAd(
                AdRequest.Builder(
                    AdConfig.bannerId()
                ).build()
            )
        }
    }

    DisposableEffect(banner) {
        onDispose {
            banner.setBannerAdEventListener(null)
            banner.destroy()
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .padding(vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        AndroidView(
            factory = { banner },
            modifier = Modifier.fillMaxWidth()
        )
    }
}
