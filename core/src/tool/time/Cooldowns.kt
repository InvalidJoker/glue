package dev.fruxz.ascend.tool.time

import java.util.concurrent.atomic.AtomicReference
import kotlin.time.ComparableTimeMark
import kotlin.time.Duration
import kotlin.time.TimeSource

/**
 * Cooldowns per [K], e.g. a player id. One instance is one kind of cooldown, so keys stay typed
 * instead of mixing unrelated cooldowns in one map. Thread-safe; expired entries are dropped
 * whenever a cooldown starts.
 */
class Cooldowns<K : Any>(private val clock: TimeSource.WithComparableMarks = TimeSource.Monotonic) {
    private val until = AtomicReference<Map<K, ComparableTimeMark>>(emptyMap())

    fun start(key: K, duration: Duration) {
        val end = clock.markNow() + duration
        until.updateAndGet { current -> active(current) + (key to end) }
    }

    /** Starts the cooldown and returns true, unless it is still running. */
    fun tryUse(key: K, duration: Duration): Boolean {
        val end = clock.markNow() + duration
        val before = until.getAndUpdate { current ->
            if (current[key]?.hasNotPassedNow() == true) current else active(current) + (key to end)
        }
        return before[key]?.hasNotPassedNow() != true
    }

    /** What is left, [Duration.ZERO] when the cooldown is not running. */
    fun remaining(key: K): Duration {
        val left = until.get()[key]?.elapsedNow()?.unaryMinus() ?: return Duration.ZERO
        return if (left.isPositive()) left else Duration.ZERO
    }

    fun isActive(key: K): Boolean = remaining(key).isPositive()

    fun clear(key: K) {
        until.updateAndGet { it - key }
    }

    fun clearAll() {
        until.set(emptyMap())
    }

    val keys: Set<K> get() = active(until.get()).keys

    private fun active(entries: Map<K, ComparableTimeMark>) = entries.filterValues { it.hasNotPassedNow() }
}
