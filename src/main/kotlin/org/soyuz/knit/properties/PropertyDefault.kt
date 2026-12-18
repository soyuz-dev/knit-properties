package org.soyuz.knit.properties

internal sealed interface PropertyDefault<out T> {
    data object Absent : PropertyDefault<Nothing>
    data class Present<T>(
        val value: T
    ) : PropertyDefault<T>

    fun getOrThrow(): T = when (this) {
        is Present -> value
        is Absent -> throw NoSuchElementException("no default value present")
    }
}

