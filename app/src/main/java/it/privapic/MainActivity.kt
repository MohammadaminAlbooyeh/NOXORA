package it.privapic

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dagger.hilt.android.AndroidEntryPoint
import it.privapic.ads.ConsentManager
import it.privapic.ui.navigation.NavGraph
import it.privapic.ui.theme.PrivaPicTheme
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var consentManager: ConsentManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        consentManager.requestConsentIfNeeded(this)

        val sharedUris: List<Uri> =
            intent?.getParcelableArrayListExtra<Uri>(EXTRA_SHARED_URIS).orEmpty()

        setContent {
            PrivaPicTheme {
                NavGraph(initialUris = sharedUris)
            }
        }
    }

    companion object {
        const val EXTRA_SHARED_URIS = "it.privapic.extra.SHARED_URIS"
    }
}
