package it.privapic.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import it.privapic.domain.model.CleanOptions
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore("settings")

enum class ThemeMode { SYSTEM, LIGHT, DARK }

/** BCP-47 tag or null for system default. */
typealias LanguageTag = String?

data class Settings(
    val cleanOptions: CleanOptions = CleanOptions.DEFAULT,
    val theme: ThemeMode = ThemeMode.SYSTEM,
    val isPro: Boolean = false,
    val saveToGallery: Boolean = false,
    val language: LanguageTag = null,
)

@Singleton
class SettingsStore @Inject constructor(@ApplicationContext private val context: Context) {

    val settings: Flow<Settings> = context.dataStore.data.map { p ->
        Settings(
            cleanOptions = CleanOptions(
                removeGps = p[REMOVE_GPS] ?: true,
                removeDate = p[REMOVE_DATE] ?: true,
                removeDevice = p[REMOVE_DEVICE] ?: true,
                removeAll = p[REMOVE_ALL] ?: false,
                keepIccProfile = p[KEEP_ICC] ?: true,
            ),
            theme = p[THEME]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: ThemeMode.SYSTEM,
            isPro = p[IS_PRO] ?: false,
            saveToGallery = p[SAVE_TO_GALLERY] ?: false,
            language = p[LANGUAGE]?.takeIf { it.isNotBlank() },
        )
    }

    suspend fun setCleanOptions(o: CleanOptions) = context.dataStore.edit {
        it[REMOVE_GPS] = o.removeGps; it[REMOVE_DATE] = o.removeDate; it[REMOVE_DEVICE] = o.removeDevice
        it[REMOVE_ALL] = o.removeAll; it[KEEP_ICC] = o.keepIccProfile
    }

    suspend fun setTheme(mode: ThemeMode) = context.dataStore.edit { it[THEME] = mode.name }
    suspend fun setPro(value: Boolean) = context.dataStore.edit { it[IS_PRO] = value }
    suspend fun setLanguage(tag: LanguageTag) = context.dataStore.edit { it[LANGUAGE] = tag ?: "" }
    suspend fun setSaveToGallery(value: Boolean) = context.dataStore.edit { it[SAVE_TO_GALLERY] = value }

    private companion object {
        val REMOVE_GPS = booleanPreferencesKey("remove_gps")
        val REMOVE_DATE = booleanPreferencesKey("remove_date")
        val REMOVE_DEVICE = booleanPreferencesKey("remove_device")
        val REMOVE_ALL = booleanPreferencesKey("remove_all")
        val KEEP_ICC = booleanPreferencesKey("keep_icc")
        val THEME = stringPreferencesKey("theme")
        val IS_PRO = booleanPreferencesKey("is_pro")
        val SAVE_TO_GALLERY = booleanPreferencesKey("save_to_gallery")
        val LANGUAGE = stringPreferencesKey("language")
    }
}
