package com.chessforge.sync

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.util.UUID
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/** Where a device was last found. */
internal data class Address(val host: String, val port: Int)

/** A device that both people have confirmed once. */
internal class Partner(val id: String, val name: String, val secret: ByteArray, val address: Address?, val syncedAtMillis: Long?) {
    fun with(name: String = this.name, address: Address? = this.address, syncedAtMillis: Long? = this.syncedAtMillis) = Partner(id, name, secret, address, syncedAtMillis)
}

/** What this device knows about itself and its partners. It belongs to the device, so it is in no backup and not moved to a new one. */
internal data class Known(val id: String, val username: String?, val hasAnswered: Boolean, val place: String, val partners: List<Partner>)

private val Context.syncStore: DataStore<Preferences> by preferencesDataStore("sync")

internal class SyncStore(private val store: DataStore<Preferences>) {

    constructor(context: Context) : this(context.syncStore)

    suspend fun read(): Known {
        val preferences = store.data.first()
        val id = preferences[ID] ?: UUID.randomUUID().toString().also { made -> store.edit { it[ID] = made } }
        return Known(id, preferences[USERNAME], preferences[ANSWERED] ?: false, preferences[PLACE].orEmpty(), partners(preferences[PARTNERS]))
    }

    suspend fun write(known: Known) {
        store.edit {
            it[ID] = known.id
            if (known.username == null) it -= USERNAME else it[USERNAME] = known.username
            it[ANSWERED] = known.hasAnswered
            it[PLACE] = known.place
            it[PARTNERS] = "${JSONArray(known.partners.map(::toJson))}"
        }
    }

    private fun toJson(partner: Partner) = JSONObject()
        .put("id", partner.id).put("name", partner.name).put("secret", partner.secret.joinToString("") { "%02x".format(it) })
        .putOpt("host", partner.address?.host).putOpt("port", partner.address?.port).putOpt("synced", partner.syncedAtMillis)

    private fun partners(text: String?): List<Partner> = try {
        JSONArray(text ?: "[]").let { array -> List(array.length(), array::getJSONObject) }.map { each ->
            Partner(
                each.getString("id"), each.getString("name"),
                each.getString("secret").chunked(2).map { it.toInt(16).toByte() }.toByteArray(),
                if (each.has("host")) Address(each.getString("host"), each.getInt("port")) else null,
                if (each.has("synced")) each.getLong("synced") else null,
            )
        }
    } catch (_: JSONException) {
        emptyList()
    }

    private companion object {
        val ID = stringPreferencesKey("id")
        val USERNAME = stringPreferencesKey("username")
        val ANSWERED = booleanPreferencesKey("answered")
        val PLACE = stringPreferencesKey("place")
        val PARTNERS = stringPreferencesKey("partners")
    }
}
