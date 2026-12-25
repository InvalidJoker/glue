package dev.fruxz.ascend.tool.service

import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

class ServiceTest {
    private val scope = TestScope(StandardTestDispatcher())

    @Test
    fun `ticks after the delay and then every interval`() {
        val seen = java.util.concurrent.CopyOnWriteArrayList<Long>()
        val running = Service("test", interval = 2.seconds, delay = 1.seconds) { seen += it.iteration }.launch(scope) { throw it }

        scope.runCurrent()
        assertEquals(emptyList(), seen)
        scope.advanceTimeBy(1.seconds)
        scope.runCurrent()
        assertEquals(listOf(0L), seen)
        scope.advanceTimeBy(4.seconds)
        scope.runCurrent()
        assertEquals(listOf(0L, 1L, 2L), seen)
        assertEquals(3, running.iterations)
        running.stop()
    }

    @Test
    fun `a failing tick is reported and the service continues`() {
        val errors = java.util.concurrent.CopyOnWriteArrayList<Throwable>()
        val running = Service("test", interval = 1.seconds) { error("boom") }.launch(scope) { errors += it }

        scope.advanceTimeBy(2.5.seconds)
        assertEquals(3, errors.size)
        assertTrue(running.isActive)
        running.stop()
    }

    @Test
    fun `STOP ends the service at the first failure`() {
        val errors = java.util.concurrent.CopyOnWriteArrayList<Throwable>()
        val running = Service("test", interval = 1.seconds, onFailure = ServiceFailure.STOP) { error("boom") }.launch(scope) { errors += it }

        scope.advanceTimeBy(5.seconds)
        assertEquals(1, errors.size)
        assertFalse(running.isActive)
    }

    @Test
    fun `stop ends the ticks`() {
        val running = Service("test", interval = 1.seconds) {}.launch(scope) { throw it }
        scope.runCurrent()
        running.stop()
        scope.advanceTimeBy(5.seconds)
        assertEquals(1, running.iterations)
        assertFalse(running.isActive)
    }
}
