package com.example.androidsemtwo.telemetry

import android.content.Context
import android.os.Bundle
import com.example.androidsemtwo.di.ApplicationContext
import com.google.firebase.FirebaseApp
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseTelemetry @Inject constructor(
    @ApplicationContext private val context: Context,
    private val userIdentityProvider: UserIdentityProvider,
) {
    private val userId: String by lazy { userIdentityProvider.userId() }

    fun initialize() {
        crashlytics()?.setUserId(userId)
        crashlytics()?.setCustomKey(KEY_USER_ID, userId)
        analytics()?.setUserId(userId)
    }

    fun logScreen(screenName: String) {
        crashlytics()?.log("screen_opened: $screenName")
        analytics()?.logEvent(
            FirebaseAnalytics.Event.SCREEN_VIEW,
            Bundle().apply {
                putString(FirebaseAnalytics.Param.SCREEN_NAME, screenName)
                putString(FirebaseAnalytics.Param.SCREEN_CLASS, screenName)
            },
        )
    }

    fun logAppInfoShown() {
        crashlytics()?.log("app_info_shown")
        analytics()?.logEvent(EVENT_APP_INFO_SHOWN, null)
    }

    fun logAppInfoClosed() {
        crashlytics()?.log("app_info_closed")
        analytics()?.logEvent(EVENT_APP_INFO_CLOSED, null)
    }

    fun logPushReceived(kind: String) {
        crashlytics()?.log("push_received: $kind")
        analytics()?.logEvent(
            EVENT_PUSH_RECEIVED,
            Bundle().apply { putString(PARAM_KIND, kind) },
        )
    }

    private fun analytics(): FirebaseAnalytics? =
        firebaseApp()?.let {
            runCatching { FirebaseAnalytics.getInstance(context) }.getOrNull()
        }

    private fun crashlytics(): FirebaseCrashlytics? =
        firebaseApp()?.let {
            runCatching { FirebaseCrashlytics.getInstance() }.getOrNull()
        }

    private fun firebaseApp(): FirebaseApp? {
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(context)
        }
        return FirebaseApp.getApps(context).firstOrNull()
    }

    private companion object {
        const val KEY_USER_ID = "user_id"
        const val EVENT_APP_INFO_SHOWN = "app_info_shown"
        const val EVENT_APP_INFO_CLOSED = "app_info_closed"
        const val EVENT_PUSH_RECEIVED = "push_received"
        const val PARAM_KIND = "kind"
    }
}
