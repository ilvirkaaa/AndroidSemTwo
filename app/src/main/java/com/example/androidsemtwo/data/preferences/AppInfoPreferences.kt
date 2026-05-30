package com.example.androidsemtwo.data.preferences

import android.content.Context
import com.example.androidsemtwo.di.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppInfoPreferences @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    fun shouldShowInfo(): Boolean =
        !preferences.getBoolean(KEY_INFO_ACCEPTED, false)

    fun markInfoAccepted() {
        preferences.edit()
            .putBoolean(KEY_INFO_ACCEPTED, true)
            .apply()
    }

    private companion object {
        const val PREFERENCES_NAME = "open_library_app_info"
        const val KEY_INFO_ACCEPTED = "info_accepted"
    }
}
