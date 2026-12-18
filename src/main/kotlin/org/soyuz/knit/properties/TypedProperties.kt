package org.soyuz.knit.properties

import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json
import java.util.Properties

class TypedProperties(
    val properties: Properties = Properties(),
) {
    operator fun contains(key: PropertyKey<*>): Boolean =
        properties.getProperty(key.name) != null


    fun remove(key: PropertyKey<*>) {
        properties.remove(key.name)
    }

    private fun <T> decode(
        value: String,
        serializer: KSerializer<T>
    ): T = Json.decodeFromString(serializer, value)

    private fun <T> encode(
        value: T,
        serializer: KSerializer<T>
    ): String = Json.encodeToString(serializer, value)

    operator fun <T> get(key: PropertyKey<T>): T {
        val raw = properties.getProperty(key.name) ?: return key.default.getOrThrow()
        return decode(raw, key.serializer)
    }

    operator fun <T> set(key: PropertyKey<T>, value: T) {
        val encoded = encode(value, key.serializer)
        properties.setProperty(key.name, encoded)
    }
}