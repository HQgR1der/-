package com.example.data.remote

import org.json.JSONObject

internal fun JSONObject.optNonNullString(key: String): String? {
    if (!has(key) || isNull(key)) return null
    val raw = optString(key, "").trim()
    return raw.takeIf { it.isNotEmpty() && !it.equals("null", ignoreCase = true) }
}
