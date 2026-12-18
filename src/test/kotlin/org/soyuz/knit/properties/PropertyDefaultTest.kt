package org.soyuz.knit.properties

import kotlin.test.*

class PropertyDefaultTest {

    @Test
    fun `getOrThrow returns present value`() {
        val default = PropertyDefault.Present(42)

        assertEquals(42, default.getOrThrow())
    }

    @Test
    fun `getOrThrow returns explicit null`() {
        val default = PropertyDefault.Present<String?>(null)

        assertNull(default.getOrThrow())
    }

    @Test
    fun `getOrThrow throws when default is absent`() {
        assertFailsWith<NoSuchElementException> {
            PropertyDefault.Absent.getOrThrow()
        }
    }

    @Test
    fun `present defaults have structural equality`() {
        assertEquals(
            PropertyDefault.Present(42),
            PropertyDefault.Present(42)
        )
    }

    @Test
    fun `absent and present null are distinct`() {
        val absent: PropertyDefault<String?> =
            PropertyDefault.Absent
        val present: PropertyDefault<String?> =
            PropertyDefault.Present(null)

        assertNotEquals(absent, present)
    }
}