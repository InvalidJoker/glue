package dev.fruxz.ascend.tool.time

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TestTimeSource

class CooldownsTest {
    private val clock = TestTimeSource()
    private val cooldowns = Cooldowns<String>(clock)

    @Test
    fun `a started cooldown runs until its duration passed`() {
        cooldowns.start("a", 5.seconds)
        clock += 3.seconds
        assertEquals(2.seconds, cooldowns.remaining("a"))
        clock += 2.seconds
        assertFalse(cooldowns.isActive("a"))
        assertEquals(Duration.ZERO, cooldowns.remaining("a"))
    }

    @Test
    fun `tryUse only succeeds when no cooldown runs`() {
        assertTrue(cooldowns.tryUse("a", 5.seconds))
        assertFalse(cooldowns.tryUse("a", 5.seconds))
        assertTrue(cooldowns.tryUse("b", 5.seconds))
        clock += 5.seconds
        assertTrue(cooldowns.tryUse("a", 5.seconds))
    }

    @Test
    fun `a failed tryUse keeps the running cooldown`() {
        cooldowns.start("a", 5.seconds)
        clock += 4.seconds
        cooldowns.tryUse("a", 10.seconds)
        assertEquals(1.seconds, cooldowns.remaining("a"))
    }

    @Test
    fun `clear ends a cooldown`() {
        cooldowns.start("a", 5.seconds)
        cooldowns.clear("a")
        assertFalse(cooldowns.isActive("a"))
    }

    @Test
    fun `expired cooldowns are not listed`() {
        cooldowns.start("a", 1.seconds)
        cooldowns.start("b", 5.seconds)
        clock += 2.seconds
        assertEquals(setOf("b"), cooldowns.keys)
    }
}
