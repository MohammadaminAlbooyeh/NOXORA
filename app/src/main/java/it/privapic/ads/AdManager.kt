package it.privapic.ads

import android.content.Context
import com.google.android.gms.ads.MobileAds
import it.privapic.data.prefs.SettingsStore
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Banner-only ad strategy. No interstitials are shown around the clean action so the
 * core flow never gets interrupted. Ads are disabled entirely for Pro users.
 */
@Singleton
class AdManager @Inject constructor(
    private val settings: SettingsStore,
    private val consent: ConsentManager,
) {
    @Volatile private var initialized = false

    fun initialize(context: Context) {
        if (initialized || !consent.canRequestAds) return
        initialized = true
        MobileAds.initialize(context) { }
    }

    val showAds: Flow<Boolean> = settings.settings.map { !it.isPro }

    companion object {
        // Google test banner id; replace in release via BuildConfig.
        const val BANNER_UNIT_ID = "ca-app-pub-3940256099942544/6300978111"
    }
}
