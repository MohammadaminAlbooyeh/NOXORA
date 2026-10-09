package it.privapic.ui.settings

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import it.privapic.R
import it.privapic.data.prefs.LanguageTag
import it.privapic.data.prefs.Settings
import it.privapic.data.prefs.SettingsStore
import it.privapic.data.prefs.ThemeMode
import it.privapic.domain.model.CleanOptions
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class SettingsViewModel @Inject constructor(private val store: SettingsStore) : ViewModel() {
    val settings = store.settings.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), Settings())
    fun setOptions(o: CleanOptions) = viewModelScope.launch { store.setCleanOptions(o) }
    fun setSaveToGallery(v: Boolean) = viewModelScope.launch { store.setSaveToGallery(v) }
    fun setTheme(mode: ThemeMode) = viewModelScope.launch { store.setTheme(mode) }
    fun setLanguage(tag: LanguageTag) = viewModelScope.launch {
        store.setLanguage(tag)
        AppCompatDelegate.setApplicationLocales(
            if (tag == null) LocaleListCompat.getEmptyLocaleList() else LocaleListCompat.forLanguageTags(tag),
        )
    }
}

private data class Language(val tag: LanguageTag, val label: String)

private val LANGUAGES = listOf(
    Language(null, ""),            // label resolved from string resource
    Language("en", "English"),
    Language("it", "Italiano"),
    Language("fa", "فارسی"),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(onBack: () -> Unit, viewModel: SettingsViewModel = hiltViewModel()) {
    val s by viewModel.settings.collectAsState()
    val o = s.cleanOptions

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null) }
                },
            )
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp).verticalScroll(rememberScrollState())) {
            SectionTitle(stringResource(R.string.settings_section_clean))
            ToggleRow(stringResource(R.string.option_remove_gps), o.removeGps, enabled = !o.removeAll) { viewModel.setOptions(o.copy(removeGps = it)) }
            ToggleRow(stringResource(R.string.option_remove_date), o.removeDate, enabled = !o.removeAll) { viewModel.setOptions(o.copy(removeDate = it)) }
            ToggleRow(stringResource(R.string.option_remove_all), o.removeAll) { viewModel.setOptions(o.copy(removeAll = it)) }
            ToggleRow(stringResource(R.string.settings_save_to_gallery), s.saveToGallery) { viewModel.setSaveToGallery(it) }

            Spacer(Modifier.height(24.dp))
            SectionTitle(stringResource(R.string.settings_section_appearance))

            Text(stringResource(R.string.settings_theme), style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(8.dp))
            val themes = ThemeMode.entries
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                themes.forEachIndexed { i, mode ->
                    SegmentedButton(
                        selected = s.theme == mode,
                        onClick = { viewModel.setTheme(mode) },
                        shape = SegmentedButtonDefaults.itemShape(i, themes.size),
                    ) {
                        Text(
                            stringResource(
                                when (mode) {
                                    ThemeMode.SYSTEM -> R.string.theme_system
                                    ThemeMode.LIGHT -> R.string.theme_light
                                    ThemeMode.DARK -> R.string.theme_dark
                                },
                            ),
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
            Text(stringResource(R.string.settings_language), style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(8.dp))
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                LANGUAGES.forEachIndexed { i, lang ->
                    SegmentedButton(
                        selected = s.language == lang.tag,
                        onClick = { viewModel.setLanguage(lang.tag) },
                        shape = SegmentedButtonDefaults.itemShape(i, LANGUAGES.size),
                    ) {
                        Text(lang.label.ifEmpty { stringResource(R.string.language_system) }, maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
    Spacer(Modifier.height(4.dp))
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, enabled: Boolean = true, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, Modifier.weight(1f))
        Switch(checked = checked, enabled = enabled, onCheckedChange = onChange)
    }
}
