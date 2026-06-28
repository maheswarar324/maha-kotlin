package org.maha.tempo

import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

class SimpleCache<K : Any, V>(
    private val ttl: Long = 1,
    private val ttlUnit: TimeUnit = TimeUnit.MINUTES,
    private val maxSize: Int = 100_000
) {

    private data class CacheEntry<V>(
        val value: V,
        val expiresAtNanos: Long
    )

    private val cache = ConcurrentHashMap<K, CacheEntry<V>>()

    private val ttlNanos = ttlUnit.toNanos(ttl)

    fun put(key: K, value: V) {

        if (cache.size >= maxSize) {
            cleanupExpiredEntries()
        }

        cache[key] = CacheEntry(
            value = value,
            expiresAtNanos = System.nanoTime() + ttlNanos
        )
    }

    fun get(key: K): V? {

        val entry = cache[key] ?: return null

        if (System.nanoTime() < entry.expiresAtNanos) {
            return entry.value
        }

        // Remove only if this is still the same entry
        cache.remove(key, entry)

        return null
    }

    fun remove(key: K): V? {
        return cache.remove(key)?.value
    }

    fun size(): Int {
        cleanupExpiredEntries()
        return cache.size
    }

    private fun cleanupExpiredEntries() {

        val now = System.nanoTime()

        cache.forEach { (key, entry) ->

            if (now >= entry.expiresAtNanos) {

                // Remove only if the entry has not been replaced
                cache.remove(key, entry)
            }
        }
    }
}