package dev.fruxz.ascend.tool.service

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineName
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicLong
import kotlin.time.Duration

enum class ServiceFailure {
    /** Report the error and run the next tick. */
    CONTINUE,

    /** Report the error and end the service. */
    STOP,
}

/**
 * Work that repeats every [interval] after a first [delay]. The interval is the pause between
 * the end of one tick and the start of the next, so ticks never overlap. Runs on the dispatcher
 * of the scope it is launched in, and ends with that scope.
 */
data class Service(
    val name: String,
    val interval: Duration,
    val delay: Duration = Duration.ZERO,
    val onFailure: ServiceFailure = ServiceFailure.CONTINUE,
    val tick: suspend (ServiceTick) -> Unit,
) {
    init {
        require(interval.isPositive()) { "interval of service $name must be positive" }
    }

    fun launch(scope: CoroutineScope, report: (Throwable) -> Unit): RunningService {
        val iterations = AtomicLong()
        val job = scope.launch(CoroutineName(name)) {
            delay(delay)
            while (isActive) {
                val failed = runTick(ServiceTick(iterations.get()), report)
                iterations.incrementAndGet()
                if (failed && onFailure == ServiceFailure.STOP) break
                delay(interval)
            }
        }
        return RunningService(this, job, iterations)
    }

    private suspend fun runTick(tick: ServiceTick, report: (Throwable) -> Unit): Boolean = try {
        tick(tick)
        false
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (error: Exception) {
        report(error)
        true
    }
}

/** [iteration] counts from 0. */
data class ServiceTick(val iteration: Long)

class RunningService internal constructor(val service: Service, private val job: Job, private val counter: AtomicLong) {
    val iterations: Long get() = counter.get()

    val isActive: Boolean get() = job.isActive

    fun stop() = job.cancel()
}
