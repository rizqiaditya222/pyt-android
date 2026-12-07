package com.pyt.app.data.log

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

/** Mengubah nilai sederhana (String, angka, Boolean, null, List, Map) menjadi JSON; selain itu dicatat sebagai teks pendek. */
internal fun Any?.keJson(): JsonElement = when (this) {
    null -> JsonNull
    is JsonElement -> this
    is Boolean -> JsonPrimitive(this)
    is Number -> JsonPrimitive(this)
    is String -> JsonPrimitive(this)
    is Enum<*> -> JsonPrimitive(name)
    is Map<*, *> -> JsonObject(entries.associate { (k, v) -> k.toString() to v.keJson() })
    is Iterable<*> -> JsonArray(map { it.keJson() })
    else -> JsonPrimitive(toString().take(PANJANG_TEKS_MAKS))
}

private const val PANJANG_TEKS_MAKS = 80
