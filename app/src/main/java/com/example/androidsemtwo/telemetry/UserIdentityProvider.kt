package com.example.androidsemtwo.telemetry

import android.content.Context
import com.example.androidsemtwo.di.ApplicationContext
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserIdentityProvider @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    fun userId(): String {
        val savedUserId = preferences.getString(KEY_USER_ID, null)
        if (!savedUserId.isNullOrBlank()) return savedUserId

        val generatedUserId = UUID.randomUUID().toString()
        preferences.edit()
            .putString(KEY_USER_ID, generatedUserId)
            .apply()
        return generatedUserId
    }

    private companion object {
        const val PREFERENCES_NAME = "open_library_user"
        const val KEY_USER_ID = "user_id"
    }
}
