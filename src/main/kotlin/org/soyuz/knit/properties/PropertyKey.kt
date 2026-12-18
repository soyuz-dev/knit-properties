package org.soyuz.knit.properties

import kotlinx.serialization.KSerializer
import kotlinx.serialization.serializer

class PropertyKey<T> internal constructor(
    val name: String,
    val serializer: KSerializer<T>,
    internal val default: PropertyDefault<T>
) {
    companion object {

        fun <T> propertyKey(
            name: String,
            serializer: KSerializer<T>,
        ): PropertyKey<T> = PropertyKey(
            name,
            serializer,
            default = PropertyDefault.Absent
        )

        fun <T> propertyKey(
            name: String,
            serializer: KSerializer<T>,
            default: T
        ): PropertyKey<T> = PropertyKey(
            name,
            serializer,
            PropertyDefault.Present(default)
        )

        inline fun <reified T> propertyKey(
            name: String,
        ): PropertyKey<T> = propertyKey(
            name,
            serializer(),
        )

        inline fun <reified T> propertyKey(
            name: String,
            default: T
        ): PropertyKey<T> = propertyKey(
            name,
            serializer(),
            default
        )
    }
}