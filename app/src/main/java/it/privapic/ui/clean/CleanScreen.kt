package it.privapic.ui.clean

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import it.privapic.R
import it.privapic.ui.components.PrimaryButton
import it.privapic.util.Share

@Composable
fun CleanScreen(
    uris: List<Uri>,
    onDone: () -> Unit,
    viewModel: CleanViewModel = hiltViewModel(),
) {
    LaunchedEffect(uris) { viewModel.start(uris) }
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (!state.finished) {
            Text(stringResource(R.string.clean_progress, state.done, state.total), style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(16.dp))
            LinearProgressIndicator(progress = { if (state.total == 0) 0f else state.done / state.total.toFloat() })
        } else {
            Text(stringResource(R.string.clean_done), style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(24.dp))
            PrimaryButton(
                text = stringResource(R.string.action_share),
                onClick = { context.startActivity(Share.intent(context, state.outputUris)) },
                enabled = state.outputUris.isNotEmpty(),
            )
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = onDone) { Text(stringResource(R.string.clean_done)) }
        }
    }
}
