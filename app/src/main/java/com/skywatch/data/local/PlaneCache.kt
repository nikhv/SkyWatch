package com.skywatch.data.local

import android.content.Context

class PlaneCache(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /**
     * Retrieves the set of ICAO24 plane IDs observed during the last scan.
     */
    fun getKnownPlaneIds(): Set<String> {
        return prefs.getStringSet(KEY_KNOWN_IDS, emptySet()) ?: emptySet()
    }

    /**
     * Replaces the cached known plane IDs with the current scanned set.
     */
    fun updateKnownPlanes(currentIds: Set<String>) {
        prefs.edit().putStringSet(KEY_KNOWN_IDS, currentIds).apply()
    }

    /**
     * Compares the current list of scanned planes with the cached ones.
     * Returns the set of plane IDs that are newly entering our airspace (current - cached).
     */
    fun findNewPlanes(currentIds: Set<String>): Set<String> {
        val knownIds = getKnownPlaneIds()
        return currentIds - knownIds
    }

    companion object {
        private const val PREFS_NAME = "skywatch_plane_cache"
        private const val KEY_KNOWN_IDS = "known_plane_ids"
    }
}
