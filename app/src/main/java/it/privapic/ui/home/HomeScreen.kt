package it.privapic.ui.home

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import it.privapic.R
import it.privapic.domain.model.Limits
import it.privapic.ui.components.BannerAd
import it.privapic.ui.components.PrimaryButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onPicked: (List<Uri>) -> Unit,
    onSettings: () -> Unit,
    onPro: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val isPro by viewModel.isPro.collectAsState()
    val showAds by viewModel.showAds.collectAsState()
    val maxItems = if (isPro) Limits.PRO_MAX_ITEMS else Limits.FREE_MAX_ITEMS

    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(maxItems = maxItems),
    ) { uris -> if (uris.isNotEmpty()) onPicked(uris) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                actions = {
                    if (!isPro) IconButton(onClick = onPro) { Icon(Icons.Default.Star, contentDescription = null) }
                    IconButton(onClick = onSettings) { Icon(Icons.Default.Settings, contentDescription = null) }
                },
            )
        },
        bottomBar = { BannerAd(show = showAds) },
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(stringResource(R.string.home_subtitle), style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(32.dp))
            PrimaryButton(
                text = stringResource(R.string.home_pick_photos),
                onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
            )
        }
    }
}
