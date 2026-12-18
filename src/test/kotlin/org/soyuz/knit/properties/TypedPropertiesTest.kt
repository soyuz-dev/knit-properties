package org.soyuz.knit.properties

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import org.soyuz.knit.properties.PropertyKey.Companion.propertyKey
import java.util.Properties
import kotlin.test.*

class TypedPropertiesTest {

    @Serializable
    private enum class Theme {
        LIGHT, DARK, SYSTEM
    }

    @Serializable
    private data class Position(
        val x: Int,
        val y: Int
    )

    @Test
    fun `integer round trip`() {
        val properties = TypedProperties()
        val key = propertyKey<Int>("count")

        properties[key] = 42

        assertEquals(42, properties[key])
    }

    @Test
    fun `float round trip`() {
        val properties = TypedProperties()
        val key = propertyKey<Float>("volume")

        properties[key] = 0.8f

        assertEquals(0.8f, properties[key])
    }

    @Test
    fun `boolean round trip`() {
        val properties = TypedProperties()
        val key = propertyKey<Boolean>("enabled")

        properties[key] = true

        assertTrue(properties[key])
    }

    @Test
    fun `string round trip`() {
        val properties = TypedProperties()
        val key = propertyKey<String>("name")

        properties[key] = "Hello, world!"

        assertEquals("Hello, world!", properties[key])
    }

    @Test
    fun `enum round trip`() {
        val properties = TypedProperties()
        val key = propertyKey<Theme>("theme")

        properties[key] = Theme.DARK

        assertEquals(Theme.DARK, properties[key])
    }

    @Test
    fun `collection round trip`() {
        val properties = TypedProperties()
        val key = propertyKey<List<Int>>("numbers")

        properties[key] = listOf(1, 2, 3)

        assertEquals(listOf(1, 2, 3), properties[key])
    }

    @Test
    fun `serializable object round trip`() {
        val properties = TypedProperties()
        val key = propertyKey<Position>("position")

        properties[key] = Position(10, 20)

        assertEquals(Position(10, 20), properties[key])
    }

    @Test
    fun `missing property returns default`() {
        val properties = TypedProperties()
        val key = propertyKey("volume", 1f)

        assertEquals(1f, properties[key])
    }

    @Test
    fun `stored value takes precedence over default`() {
        val properties = TypedProperties()
        val key = propertyKey("volume", 1f)

        properties[key] = 0.5f

        assertEquals(0.5f, properties[key])
    }

    @Test
    fun `missing property without default throws`() {
        val properties = TypedProperties()
        val key = propertyKey<Int>("count")

        assertFailsWith<NoSuchElementException> {
            properties[key]
        }
    }

    @Test
    fun `missing nullable property without default throws`() {
        val properties = TypedProperties()
        val key = propertyKey<String?>("name")

        assertFailsWith<NoSuchElementException> {
            properties[key]
        }
    }

    @Test
    fun `explicit null default is returned`() {
        val properties = TypedProperties()
        val key = propertyKey<String?>("name", null)

        assertNull(properties[key])
    }

    @Test
    fun `stored null takes precedence over non-null default`() {
        val properties = TypedProperties()
        val key = propertyKey<String?>("name", "default")

        properties[key] = null

        assertNull(properties[key])
    }

    @Test
    fun `literal null string is preserved`() {
        val properties = TypedProperties()
        val key = propertyKey<String?>("name")

        properties[key] = "null"

        assertEquals("null", properties[key])
    }

    @Test
    fun `empty string is preserved`() {
        val properties = TypedProperties()
        val key = propertyKey<String>("name")

        properties[key] = ""

        assertEquals("", properties[key])
    }

    @Test
    fun `contains returns true for stored property`() {
        val properties = TypedProperties()
        val key = propertyKey<Int>("count")

        properties[key] = 42

        assertTrue(key in properties)
    }

    @Test
    fun `contains returns true for stored null`() {
        val properties = TypedProperties()
        val key = propertyKey<String?>("name")

        properties[key] = null

        assertTrue(key in properties)
    }

    @Test
    fun `contains ignores Knit default`() {
        val properties = TypedProperties()
        val key = propertyKey("count", 42)

        assertFalse(key in properties)
    }

    @Test
    fun `setting property overwrites previous value`() {
        val properties = TypedProperties()
        val key = propertyKey<Int>("count")

        properties[key] = 10
        properties[key] = 20

        assertEquals(20, properties[key])
    }

    @Test
    fun `removing property restores Knit default`() {
        val properties = TypedProperties()
        val key = propertyKey("count", 42)

        properties[key] = 10
        properties.remove(key)

        assertFalse(key in properties)
        assertEquals(42, properties[key])
    }

    @Test
    fun `removing absent property does nothing`() {
        val properties = TypedProperties()
        val key = propertyKey<Int>("count")

        properties.remove(key)

        assertFalse(key in properties)
    }

    @Test
    fun `backing instance is retained`() {
        val raw = Properties()
        val properties = TypedProperties(raw)

        assertSame(raw, properties.properties)
    }

    @Test
    fun `external mutations are visible through wrapper`() {
        val raw = Properties()
        val properties = TypedProperties(raw)
        val key = propertyKey<Int>("count")

        raw.setProperty("count", "42")

        assertEquals(42, properties[key])
    }

    @Test
    fun `wrapper mutations are visible through backing instance`() {
        val raw = Properties()
        val properties = TypedProperties(raw)
        val key = propertyKey<Int>("count")

        properties[key] = 42

        assertEquals("42", raw.getProperty("count"))
    }

    @Test
    fun `inherited Java default takes precedence over Knit default`() {
        val defaults = Properties()
        defaults.setProperty("count", "10")

        val properties = TypedProperties(Properties(defaults))
        val key = propertyKey("count", 42)

        assertEquals(10, properties[key])
        assertTrue(key in properties)
    }

    @Test
    fun `removing override reveals inherited Java default`() {
        val defaults = Properties()
        defaults.setProperty("count", "10")

        val properties = TypedProperties(Properties(defaults))
        val key = propertyKey<Int>("count")

        properties[key] = 20

        assertEquals(20, properties[key])

        properties.remove(key)

        assertEquals(10, properties[key])
        assertTrue(key in properties)
    }

    @Test
    fun `malformed stored value throws instead of returning default`() {
        val raw = Properties()
        raw.setProperty("count", "invalid")

        val properties = TypedProperties(raw)
        val key = propertyKey("count", 42)

        assertFailsWith<SerializationException> {
            properties[key]
        }
    }
}