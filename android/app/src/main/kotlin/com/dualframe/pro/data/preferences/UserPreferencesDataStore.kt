package com.dualframe.pro.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.dualframe.pro.domain.model.*
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

@Singleton
class UserPreferencesDataStore @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private object Keys {
        val VIDEO_RESOLUTION = stringPreferencesKey("video_resolution")
        val VIDEO_FPS = intPreferencesKey("video_fps")
        val VIDEO_CODEC = stringPreferencesKey("video_codec")
        val VIDEO_BITRATE = intPreferencesKey("video_bitrate_kbps")
        val AUDIO_SOURCE = stringPreferencesKey("audio_source")
        val AUDIO_QUALITY = intPreferencesKey("audio_quality_kbps")
        val NOISE_REDUCTION = booleanPreferencesKey("noise_reduction")
        val PIP_POSITION = stringPreferencesKey("pip_position")
        val PIP_SIZE = stringPreferencesKey("pip_size")
        val PIP_SHAPE = stringPreferencesKey("pip_shape")
        val DISPLAY_MODE = stringPreferencesKey("display_mode")
        val SAVE_FOLDER = stringPreferencesKey("save_folder")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val VOLUME_TRIGGER = booleanPreferencesKey("volume_trigger_record")
        val IS_PRO_UNLOCKED = booleanPreferencesKey("is_pro_unlocked")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
    }

    val preferences: Flow<UserPreferences> = context.dataStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { prefs ->
            UserPreferences(
                videoResolution = prefs[Keys.VIDEO_RESOLUTION] ?: "1080p",
                videoFps = prefs[Keys.VIDEO_FPS] ?: 30,
                videoCodec = prefs[Keys.VIDEO_CODEC] ?: "H264",
                videoBitrateKbps = prefs[Keys.VIDEO_BITRATE] ?: 20_000,
                audioSource = prefs[Keys.AUDIO_SOURCE] ?: "MIC",
                audioQualityKbps = prefs[Keys.AUDIO_QUALITY] ?: 256,
                noiseReduction = prefs[Keys.NOISE_REDUCTION] ?: false,
                pipPosition = PipPosition.valueOf(prefs[Keys.PIP_POSITION] ?: PipPosition.BOTTOM_RIGHT.name),
                pipSize = PipSize.valueOf(prefs[Keys.PIP_SIZE] ?: PipSize.MEDIUM.name),
                pipShape = PipShape.valueOf(prefs[Keys.PIP_SHAPE] ?: PipShape.RECTANGLE.name),
                displayMode = DisplayMode.valueOf(prefs[Keys.DISPLAY_MODE] ?: DisplayMode.PIP.name),
                saveFolder = prefs[Keys.SAVE_FOLDER] ?: "Movies/DualFrame",
                keepScreenOn = prefs[Keys.KEEP_SCREEN_ON] ?: true,
                volumeTriggerRecord = prefs[Keys.VOLUME_TRIGGER] ?: false,
                isProUnlocked = prefs[Keys.IS_PRO_UNLOCKED] ?: false,
                onboardingDone = prefs[Keys.ONBOARDING_DONE] ?: false,
            )
        }

    suspend fun update(preferences: UserPreferences) {
        context.dataStore.edit { prefs ->
            prefs[Keys.VIDEO_RESOLUTION] = preferences.videoResolution
            prefs[Keys.VIDEO_FPS] = preferences.videoFps
            prefs[Keys.VIDEO_CODEC] = preferences.videoCodec
            prefs[Keys.VIDEO_BITRATE] = preferences.videoBitrateKbps
            prefs[Keys.AUDIO_SOURCE] = preferences.audioSource
            prefs[Keys.AUDIO_QUALITY] = preferences.audioQualityKbps
            prefs[Keys.NOISE_REDUCTION] = preferences.noiseReduction
            prefs[Keys.PIP_POSITION] = preferences.pipPosition.name
            prefs[Keys.PIP_SIZE] = preferences.pipSize.name
            prefs[Keys.PIP_SHAPE] = preferences.pipShape.name
            prefs[Keys.DISPLAY_MODE] = preferences.displayMode.name
            prefs[Keys.SAVE_FOLDER] = preferences.saveFolder
            prefs[Keys.KEEP_SCREEN_ON] = preferences.keepScreenOn
            prefs[Keys.VOLUME_TRIGGER] = preferences.volumeTriggerRecord
            prefs[Keys.IS_PRO_UNLOCKED] = preferences.isProUnlocked
            prefs[Keys.ONBOARDING_DONE] = preferences.onboardingDone
        }
    }

    suspend fun setProUnlocked(unlocked: Boolean) {
        context.dataStore.edit { it[Keys.IS_PRO_UNLOCKED] = unlocked }
    }

    suspend fun setOnboardingDone(done: Boolean) {
        context.dataStore.edit { it[Keys.ONBOARDING_DONE] = done }
    }

    suspend fun reset() {
        context.dataStore.edit { it.clear() }
    }
}
