package it.privapic.ui.inspect

import android.net.Uri
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import it.privapic.R
import it.privapic.ui.components.ImagePreview
import it.privapic.ui.components.MetadataRow
import it.privapic.ui.components.PrimaryButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InspectScreen(
    uris: List<Uri>,
    onClean: () -> Unit,
    onBack: () -> Unit,
    viewModel: InspectViewModel = hiltViewModel(),
) {
    LaunchedEffect(uris) { viewModel.load(uris) }
    val items by viewModel.items.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.inspect_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null) }
                },
            )
        },
        bottomBar = {
            PrimaryButton(
                text = stringResource(R.string.clean_action),
                onClick = onClean,
                enabled = items.isNotEmpty(),
                modifier = Modifier.padding(16.dp),
            )
        },
    ) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding), contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp)) {
            items(items) { entry ->
                Column {
                    ImagePreview(Uri.parse(entry.item.uri))
                    Spacer(Modifier.height(8.dp))
                    Text(entry.item.displayName, style = MaterialTheme.typography.titleMedium)
                    val m = entry.metadata
                    MetadataRow("GPS", m.gps?.let { "${it.latitude}, ${it.longitude}" })
                    MetadataRow("Date", m.dateTime)
                    MetadataRow("Device", listOfNotNull(m.make, m.model).joinToString(" ").ifBlank { null })
                    MetadataRow("Software", m.software)
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }
}
