package it.privapic

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import it.privapic.ads.AdManager
import it.privapic.ads.ConsentManager
import javax.inject.Inject

@HiltAndroidApp
class PrivaPicApp : Application() {

    @Inject lateinit var consentManager: ConsentManager
    @Inject lateinit var adManager: AdManager

    override fun onCreate() {
        super.onCreate()
        // AppCompat restores persisted locales automatically via AppLocalesMetadataHolderService.
        // UMP consent must be resolved before the Mobile Ads SDK is initialised.
        consentManager.onConsentReady { adManager.initialize(this) }
    }
}
