
package com.shahabmillizai.learnkorean.ads

object AdConfig {

    // Start.io
    const val START_IO_APP_ID = "210777317"

    // Existing AdMob configuration
    const val ADMOB_APP_ID =
        "ca-app-pub-2790436784008422~8320873870"

    // Yandex app
    const val YANDEX_APP_ID = "20375564"

    // Yandex production ad units
    const val YANDEX_BANNER_ID =
        "R-M-20375564-2"

    const val YANDEX_INTERSTITIAL_ID =
        "R-M-20375564-3"

    const val YANDEX_REWARDED_ID =
        "R-M-20375564-1"

    const val TAG = "LearnKoreanAds"

    @Volatile
    var sdkReady = false

    @Volatile
    var yandexSdkReady = false

    fun bannerId(): String = YANDEX_BANNER_ID

    fun interstitialId(): String = YANDEX_INTERSTITIAL_ID

    fun rewardedId(): String = YANDEX_REWARDED_ID
}
