
package com.shahabmillizai.learnkorean.ads

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

object AdConfig {

    const val START_IO_APP_ID = "210777317"

    const val ADMOB_APP_ID =
        "ca-app-pub-2790436784008422~8320873870"

    const val YANDEX_APP_ID = "20375564"

    const val YANDEX_BANNER_ID =
        "R-M-20375564-2"

    const val YANDEX_INTERSTITIAL_ID =
        "R-M-20375564-3"

    const val YANDEX_REWARDED_ID =
        "R-M-20375564-1"

    const val TAG = "LearnKoreanAds"

    @Volatile
    var sdkReady = false

    // Observable state: Compose redraws when Yandex initializes.
    var yandexSdkReady by mutableStateOf(false)

    fun bannerId(): String = YANDEX_BANNER_ID

    fun interstitialId(): String = YANDEX_INTERSTITIAL_ID

    fun rewardedId(): String = YANDEX_REWARDED_ID
}
