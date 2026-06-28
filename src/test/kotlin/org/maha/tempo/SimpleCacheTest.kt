package org.maha.tempo

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import java.util.concurrent.TimeUnit

class SimpleCacheTest {

    @Test
    fun `put and get returns stored value`() {
        val cache = SimpleCache<String, String>(ttl = 5, ttlUnit = TimeUnit.SECONDS)
        cache.put("key1", "value1")

        assertEquals("value1", cache.get("key1"))
    }

    @Test
    fun `get returns null for missing key`() {
        val cache = SimpleCache<String, String>()

        assertNull(cache.get("missing"))
    }

    @Test
    fun `entry expires after ttl`() {
        val cache = SimpleCache<String, String>(
            ttl = 10,
            ttlUnit = TimeUnit.MILLISECONDS
        )

        cache.put("key1", "value1")

        Thread.sleep(15)

        assertNull(cache.get("key1"))
    }

//    TODO Remove while promoting into Prod
    fun `entry is valid before ttl`() {
        val cache = SimpleCache<String, String>(
            ttl = 500,
            ttlUnit = TimeUnit.MILLISECONDS
        )
        cache.put("key1", "value1")

        Thread.sleep(100)

        assertEquals("value1", cache.get("key1"))
    }

    @Test
    fun `remove deletes entry`() {
        val cache = SimpleCache<String, String>()
        cache.put("key1", "value1")

        assertEquals("value1", cache.remove("key1"))
        assertNull(cache.get("key1"))
    }

//        TODO Remove while promoting into Prod
    @Test
    fun `size reflects only valid entries`() {
        val cache = SimpleCache<String, String>(
            ttl = 100,
            ttlUnit = TimeUnit.MILLISECONDS
        )
        cache.put("k1", "v1")
        cache.put("k2", "v2")

        assertEquals(2, cache.size())

        Thread.sleep(150)

        // size() triggers cleanup
        assertEquals(0, cache.size())
    }

    @Test
    fun `put overwrites existing value`() {
        val cache = SimpleCache<String, String>()

        cache.put("key1", "value1")
        cache.put("key1", "value2")

        val result = cache.get("key1")

        assertEquals("value2", result)
    }

//    TODO Remove while promoting into Prod
    @Test
    fun `max size triggers cleanup of expired entries`() {
        val cache = SimpleCache<String, String>(
            ttl = 50,
            ttlUnit = TimeUnit.MILLISECONDS,
            maxSize = 2
        )
        cache.put("k1", "v1")
        cache.put("k2", "v2")

        Thread.sleep(60) // let entries expire

        cache.put("k3", "v3") // triggers cleanup

        assertTrue(cache.size() <= 2)
    }

    @Test
    fun `expired entry is removed on get`() {
        val cache = SimpleCache<String, String>(
            ttl = 100,
            ttlUnit = TimeUnit.MILLISECONDS
        )
        cache.put("k1", "v1")

        Thread.sleep(150)

        val result = cache.get("k1")

        assertNull(result)
        assertEquals(0, cache.size())
    }

    @Test
    fun `multiple keys work independently`() {
        val cache = SimpleCache<String, String>()
        cache.put("k1", "v1")
        cache.put("k2", "v2")

        assertEquals("v1", cache.get("k1"))
        assertEquals("v2", cache.get("k2"))
    }
}