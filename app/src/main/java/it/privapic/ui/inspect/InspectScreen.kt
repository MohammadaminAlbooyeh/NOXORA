package it.privapic.ui.inspect

import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import it.privapic.R
import it.privapic.domain.model.Limits
import it.privapic.domain.model.Metadata
import it.privapic.ui.components.ImagePreview
import it.privapic.ui.components.PrimaryButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InspectScreen(
    uris: List<Uri>,
    onClean: (List<Uri>) -> Unit,
    onBack: () -> Unit,
    onPro: () -> Unit,
    viewModel: InspectViewModel = hiltViewModel(),
) {
    LaunchedEffect(uris) { viewModel.load(uris) }
    val state by viewModel.state.collectAsState()

    state.droppedByFreeLimit?.let {
        FreeLimitDialog(
            kept = state.items.size,
            onContinue = viewModel::dismissLimitDialog,
            onPro = { viewModel.dismissLimitDialog(); onPro() },
        )
    }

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
                onClick = { onClean(viewModel.acceptedUris) },
                enabled = !state.loading && state.items.isNotEmpty(),
                modifier = Modifier.padding(16.dp),
            )
        },
    ) { padding ->
        if (state.loading) {
            Column(Modifier.fillMaxSize().padding(padding), Arrangement.Center, Alignment.CenterHorizontally) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp)) {
            items(state.items, key = { it.item.uri }) { entry ->
                InspectCard(entry)
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun InspectCard(entry: InspectItem) {
    var expanded by remember { mutableStateOf(false) }
    Card {
        Column(Modifier.padding(12.dp)) {
            ImagePreview(Uri.parse(entry.item.uri))
            Spacer(Modifier.height(8.dp))
            Text(entry.item.displayName, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))

            if (!entry.before.hasSensitiveData && entry.before.rawTags.isEmpty()) {
                Text(stringResource(R.string.inspect_no_metadata), color = MaterialTheme.colorScheme.primary)
                return@Column
            }

            // Header row: Before | After
            Row(Modifier.fillMaxWidth()) {
                Spacer(Modifier.weight(1f))
                Text(stringResource(R.string.inspect_before), Modifier.weight(1f), style = MaterialTheme.typography.labelMedium)
                Text(stringResource(R.string.inspect_after), Modifier.weight(1f), style = MaterialTheme.typography.labelMedium)
            }
            HorizontalDivider(Modifier.padding(vertical = 4.dp))

            CompareRow(stringResource(R.string.label_gps), entry.before.gps?.format(), entry.after.gps?.format())
            CompareRow(stringResource(R.string.label_date), entry.before.dateTime, entry.after.dateTime)
            CompareRow(stringResource(R.string.label_device), entry.before.device(), entry.after.device())
            CompareRow(stringResource(R.string.label_software), entry.before.software, entry.after.software)
            CompareRow(
                stringResource(R.string.label_orientation),
                entry.before.orientation?.takeIf { it > 1 }?.toString(),
                entry.after.orientation?.takeIf { it > 1 }?.toString(),
            )

            if (entry.before.rawTags.isNotEmpty()) {
                Row(
                    Modifier.fillMaxWidth().clickable { expanded = !expanded }.padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        stringResource(R.string.inspect_all_tags, entry.before.rawTags.size),
                        Modifier.weight(1f),
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Icon(if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = null)
                }
                AnimatedVisibility(expanded) {
                    Column {
                        entry.before.rawTags.toSortedMap().forEach { (tag, value) ->
                            val kept = entry.after.rawTags.containsKey(tag)
                            Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                                Text(tag, Modifier.weight(1.2f), style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace)
                                Text(value, Modifier.weight(1.5f), style = MaterialTheme.typography.bodySmall, maxLines = 2)
                                Text(
                                    stringResource(if (kept) R.string.inspect_will_keep else R.string.inspect_will_remove),
                                    Modifier.weight(0.8f),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (kept) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompareRow(label: String, before: String?, after: String?) {
    if (before == null) return
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(before, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, maxLines = 2)
        Text(
            after ?: "—",
            Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            color = if (after == null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
        )
    }
}

@Composable
private fun FreeLimitDialog(kept: Int, onContinue: () -> Unit, onPro: () -> Unit) {
    AlertDialog(
        onDismissRequest = onContinue,
        title = { Text(stringResource(R.string.free_limit_title)) },
        text = { Text(stringResource(R.string.free_limit_message, Limits.FREE_MAX_ITEMS)) },
        confirmButton = { TextButton(onClick = onPro) { Text(stringResource(R.string.pro_buy)) } },
        dismissButton = { TextButton(onClick = onContinue) { Text(stringResource(R.string.free_limit_continue, kept)) } },
    )
}

private fun it.privapic.domain.model.GpsLocation.format() = "%.4f, %.4f".format(latitude, longitude)
private fun Metadata.device() = listOfNotNull(make, model).joinToString(" ").ifBlank { null }
