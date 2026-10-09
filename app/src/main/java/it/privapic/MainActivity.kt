package it.privapic

import android.net.Uri
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.content.IntentCompat
import dagger.hilt.android.AndroidEntryPoint
import it.privapic.ads.ConsentManager
import it.privapic.data.prefs.SettingsStore
import it.privapic.data.prefs.ThemeMode
import it.privapic.ui.navigation.NavGraph
import it.privapic.ui.theme.PrivaPicTheme
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    @Inject lateinit var consentManager: ConsentManager
    @Inject lateinit var settingsStore: SettingsStore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        consentManager.requestConsentIfNeeded(this)

        val sharedUris: List<Uri> =
            IntentCompat.getParcelableArrayListExtra(intent, EXTRA_SHARED_URIS, Uri::class.java).orEmpty()

        setContent {
            val settings by settingsStore.settings.collectAsState(initial = null)
            val dark = when (settings?.theme) {
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
                else -> isSystemInDarkTheme()
            }
            PrivaPicTheme(darkTheme = dark) {
                NavGraph(initialUris = sharedUris)
            }
        }
    }

    companion object {
        const val EXTRA_SHARED_URIS = "it.privapic.extra.SHARED_URIS"
    }
}
