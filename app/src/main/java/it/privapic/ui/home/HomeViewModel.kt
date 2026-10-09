package it.privapic.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import it.privapic.ads.AdManager
import it.privapic.data.prefs.SettingsStore
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class HomeViewModel @Inject constructor(
    settings: SettingsStore,
    adManager: AdManager,
) : ViewModel() {
    val isPro: StateFlow<Boolean> = settings.settings.map { it.isPro }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    val showAds: StateFlow<Boolean> = adManager.showAds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)
}
