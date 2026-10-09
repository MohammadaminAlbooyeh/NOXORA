package it.privapic.ads

import android.app.Activity
import android.content.Context
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** Google User Messaging Platform (GDPR / EU consent). */
@Singleton
class ConsentManager @Inject constructor(@ApplicationContext private val context: Context) {

    private val consentInfo: ConsentInformation = UserMessagingPlatform.getConsentInformation(context)
    private var onReady: (() -> Unit)? = null

    val canRequestAds: Boolean get() = consentInfo.canRequestAds()

    fun onConsentReady(block: () -> Unit) {
        onReady = block
        if (canRequestAds) block()
    }

    fun requestConsentIfNeeded(activity: Activity) {
        val params = ConsentRequestParameters.Builder().setTagForUnderAgeOfConsent(false).build()
        consentInfo.requestConsentInfoUpdate(
            activity, params,
            {
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) {
                    if (canRequestAds) onReady?.invoke()
                }
            },
            { /* form error: ads simply won't load */ },
        )
        if (canRequestAds) onReady?.invoke()
    }

    fun showPrivacyOptions(activity: Activity) {
        UserMessagingPlatform.showPrivacyOptionsForm(activity) { }
    }
}
