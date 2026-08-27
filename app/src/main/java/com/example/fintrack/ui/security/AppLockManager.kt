package com.example.fintrack.ui.security

import android.content.Context
import androidx.core.content.edit

class AppLockManager(
    context: Context
) {

    private val preferences =
        context.getSharedPreferences(
            "fintrack_security",
            Context.MODE_PRIVATE
        )

    companion object {

        private const val KEY_APP_LOCK_ENABLED =
            "app_lock_enabled"
    }

    fun isAppLockEnabled(): Boolean {

        return preferences.getBoolean(
            KEY_APP_LOCK_ENABLED,
            false
        )
    }

    fun enableAppLock() {

        preferences.edit {
            putBoolean(
                KEY_APP_LOCK_ENABLED,
                true
            )
        }
    }

    fun disableAppLock() {

        preferences.edit {
            putBoolean(
                KEY_APP_LOCK_ENABLED,
                false
            )
        }
    }
}