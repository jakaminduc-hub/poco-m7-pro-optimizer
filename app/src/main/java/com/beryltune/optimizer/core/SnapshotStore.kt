package com.beryltune.optimizer.core

import android.content.Context
import com.beryltune.optimizer.model.SettingSnapshotEntry
import com.beryltune.optimizer.model.SettingsNamespace
import org.json.JSONArray
import org.json.JSONObject

/**
 * Persists the original setting values before BerylTune modifies them,
 * allowing safe, verified 1-click rollback without losing factory behavior.
 */
class SnapshotStore(context: Context) {

    private val prefs = context.getSharedPreferences("beryltune_store", Context.MODE_PRIVATE)

    fun saveOriginalIfAbsent(entry: SettingSnapshotEntry) {
        val currentMap = loadSnapshotMap().toMutableMap()
        val id = "${entry.namespace.cliName}:${entry.key}"
        if (!currentMap.containsKey(id)) {
            currentMap[id] = entry
            persistMap(currentMap)
        }
    }

    fun getSnapshots(): List<SettingSnapshotEntry> = loadSnapshotMap().values.toList()

    fun clearSnapshots() {
        prefs.edit().remove(KEY_SNAPSHOTS).apply()
    }

    fun setActiveProfileId(profileId: String?) {
        prefs.edit().putString(KEY_ACTIVE_PROFILE, profileId).apply()
    }

    fun getActiveProfileId(): String? = prefs.getString(KEY_ACTIVE_PROFILE, null)

    fun getLastAppliedTimestamp(): String? = prefs.getString(KEY_LAST_APPLIED, null)

    fun setLastAppliedTimestamp(ts: String?) {
        prefs.edit().putString(KEY_LAST_APPLIED, ts).apply()
    }

    private fun loadSnapshotMap(): Map<String, SettingSnapshotEntry> {
        val raw = prefs.getString(KEY_SNAPSHOTS, null) ?: return emptyMap()
        return try {
            val array = JSONArray(raw)
            val result = LinkedHashMap<String, SettingSnapshotEntry>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val ns = SettingsNamespace.entries.firstOrNull { it.cliName == obj.getString("ns") }
                    ?: continue
                val key = obj.getString("key")
                val orig = if (obj.isNull("orig")) null else obj.getString("orig")
                result["${ns.cliName}:$key"] = SettingSnapshotEntry(ns, key, orig)
            }
            result
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun persistMap(map: Map<String, SettingSnapshotEntry>) {
        val array = JSONArray()
        map.values.forEach { entry ->
            val obj = JSONObject()
                .put("ns", entry.namespace.cliName)
                .put("key", entry.key)
            if (entry.originalValue == null) {
                obj.put("orig", JSONObject.NULL)
            } else {
                obj.put("orig", entry.originalValue)
            }
            array.put(obj)
        }
        prefs.edit().putString(KEY_SNAPSHOTS, array.toString()).apply()
    }

    companion object {
        private const val KEY_SNAPSHOTS = "original_settings_snapshots"
        private const val KEY_ACTIVE_PROFILE = "active_profile_id"
        private const val KEY_LAST_APPLIED = "last_applied_ts"
    }
}
