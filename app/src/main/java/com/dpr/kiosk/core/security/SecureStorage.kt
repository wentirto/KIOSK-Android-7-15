package com.dpr.kiosk.core.security

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class SecureStorage(
    context: Context
) {

    companion object {

        private const val PREFS_NAME =
            "dpr_kiosk_secure_storage"

        private const val KEY_DEVICE_ID =
            "device_id"

        private const val KEY_DISPLAY_ID =
            "display_id"

        private const val KEY_DEVICE_UUID =
            "device_uuid"

        private const val KEY_ACCESS_TOKEN =
            "access_token"
    }

    private val applicationContext =
        context.applicationContext

    private val masterKey: MasterKey =
        MasterKey.Builder(
            applicationContext
        )
            .setKeyScheme(
                MasterKey.KeyScheme.AES256_GCM
            )
            .build()

    private val sharedPreferences =
        createEncryptedPreferences()

    private fun createEncryptedPreferences():

            android.content.SharedPreferences {

        return try {

            EncryptedSharedPreferences.create(
                applicationContext,
                PREFS_NAME,
                masterKey,

                EncryptedSharedPreferences
                    .PrefKeyEncryptionScheme
                    .AES256_SIV,

                EncryptedSharedPreferences
                    .PrefValueEncryptionScheme
                    .AES256_GCM
            )

        } catch (exception: Exception) {

            applicationContext
                .deleteSharedPreferences(
                    PREFS_NAME
                )

            EncryptedSharedPreferences.create(
                applicationContext,
                PREFS_NAME,
                masterKey,

                EncryptedSharedPreferences
                    .PrefKeyEncryptionScheme
                    .AES256_SIV,

                EncryptedSharedPreferences
                    .PrefValueEncryptionScheme
                    .AES256_GCM
            )
        }
    }

    fun saveRegistration(
        deviceId: Long,
        displayId: Long,
        deviceUuid: String,
        accessToken: String
    ) {

        sharedPreferences
            .edit()
            .putLong(
                KEY_DEVICE_ID,
                deviceId
            )
            .putLong(
                KEY_DISPLAY_ID,
                displayId
            )
            .putString(
                KEY_DEVICE_UUID,
                deviceUuid
            )
            .putString(
                KEY_ACCESS_TOKEN,
                accessToken
            )
            .apply()
    }

    fun getDeviceId(): Long? {

        val value =
            sharedPreferences.getLong(
                KEY_DEVICE_ID,
                -1L
            )

        return if (value == -1L) {
            null
        } else {
            value
        }
    }

    fun getDisplayId(): Long? {

        val value =
            sharedPreferences.getLong(
                KEY_DISPLAY_ID,
                -1L
            )

        return if (value == -1L) {
            null
        } else {
            value
        }
    }

    fun getDeviceUuid(): String? {

        return sharedPreferences
            .getString(
                KEY_DEVICE_UUID,
                null
            )
    }

    fun getAccessToken(): String? {

        return sharedPreferences
            .getString(
                KEY_ACCESS_TOKEN,
                null
            )
    }

    fun isRegistered(): Boolean {

        return !getAccessToken()
            .isNullOrBlank()
    }

    fun clearRegistration() {

        sharedPreferences
            .edit()
            .remove(KEY_DEVICE_ID)
            .remove(KEY_DISPLAY_ID)
            .remove(KEY_DEVICE_UUID)
            .remove(KEY_ACCESS_TOKEN)
            .apply()
    }
}