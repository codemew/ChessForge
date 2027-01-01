package com.chessforge.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.PowerManager
import androidx.core.content.ContextCompat
import com.chessforge.data.BatterySaving
import com.chessforge.data.Settings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/** Whether battery is to be saved, as the player has chosen and the phone is set. */
class PowerSaving(private val context: Context, settings: Flow<Settings>, scope: CoroutineScope) {
    private val power = context.getSystemService(PowerManager::class.java)
    private val battery = context.getSystemService(BatteryManager::class.java)

    val isOn: StateFlow<Boolean> = combine(settings, phoneSaves()) { chosen, phoneSaves ->
        when (chosen.batterySaving) {
            BatterySaving.WITH_PHONE -> phoneSaves
            BatterySaving.ON -> true
            BatterySaving.OFF -> false
        }
    }.stateIn(scope, SharingStarted.Eagerly, false)

    /** Whether work that nobody is waiting for may be done now. */
    val hasPlenty: Boolean get() = !isOn.value || battery.isCharging

    private fun phoneSaves(): Flow<Boolean> = callbackFlow {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                trySend(power.isPowerSaveMode)
            }
        }
        ContextCompat.registerReceiver(context, receiver, IntentFilter(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED), ContextCompat.RECEIVER_NOT_EXPORTED)
        send(power.isPowerSaveMode)
        awaitClose { context.unregisterReceiver(receiver) }
    }
}
