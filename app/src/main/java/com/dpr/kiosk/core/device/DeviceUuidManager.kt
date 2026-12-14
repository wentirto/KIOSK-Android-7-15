package com.dpr.kiosk.core.device

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import java.util.UUID

private val Context.deviceDataStore by preferencesDataStore(
    name = "dpr_kiosk_device"
)

class DeviceUuidManager(
    private val context: Context
) {

    companion object {
        private val DEVICE_UUID_KEY =
            stringPreferencesKey("device_uuid")
    }

    suspend fun getOrCreateDeviceUuid(): String {

        val preferences =
            context.deviceDataStore.data.first()

        val existingUuid =
            preferences[DEVICE_UUID_KEY]

        if (existingUuid != null) {
            return existingUuid
        }

        val newUuid =
            UUID.randomUUID().toString()

        context.deviceDataStore.edit { preferences ->
            preferences[DEVICE_UUID_KEY] = newUuid
        }

        return newUuid
    }
}