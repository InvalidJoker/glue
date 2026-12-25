package dev.fruxz.ascend.tool.shape

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * A volume in a grid of unit cells (blocks, voxels). [blocks] are the cells whose center lies
 * inside, [outline] are points on the edges or surface, spaced about `step` apart, e.g. to draw
 * the shape with particles.
 */
sealed interface Shape {
    val min: Vec
    val max: Vec
    val volume: Double
    val center: Vec

    operator fun contains(point: Vec): Boolean

    fun translate(offset: Vec): Shape

    fun outline(step: Double = 0.5): List<Vec>

    fun blocks(): Sequence<BlockPos> {
        // Only blocks whose center can lie inside are candidates.
        val from = Vec(ceil(min.x - 0.5), ceil(min.y - 0.5), ceil(min.z - 0.5)).block
        val to = (max - Vec(0.5, 0.5, 0.5)).block
        return sequence {
            for (x in from.x..to.x) for (y in from.y..to.y) for (z in from.z..to.z) {
                val block = BlockPos(x, y, z)
                if (block.center in this@Shape) yield(block)
            }
        }
    }
}

data class Cuboid(override val min: Vec, override val max: Vec) : Shape {
    init {
        require(min.x <= max.x && min.y <= max.y && min.z <= max.z) { "min $min must not exceed max $max, use Cuboid.between" }
    }

    val size: Vec get() = max - min

    override val volume: Double get() = size.x * size.y * size.z

    override val center: Vec get() = (min + max) * 0.5

    override fun contains(point: Vec) =
        point.x in min.x..max.x && point.y in min.y..max.y && point.z in min.z..max.z

    override fun translate(offset: Vec) = Cuboid(min + offset, max + offset)

    override fun outline(step: Double): List<Vec> {
        val corners = listOf(min.x, max.x).flatMap { x -> listOf(min.y, max.y).flatMap { y -> listOf(min.z, max.z).map { z -> Vec(x, y, z) } } }
        val edges = corners.flatMapIndexed { i, a -> corners.drop(i + 1).filter { b -> differsInOneAxis(a, b) }.map { b -> a to b } }
        return edges.flatMap { (a, b) -> Sampling.segment(a, b, step) }.distinct()
    }

    private fun differsInOneAxis(a: Vec, b: Vec) = listOf(a.x != b.x, a.y != b.y, a.z != b.z).count { it } == 1

    companion object {
        fun between(a: Vec, b: Vec) = Cuboid(Vec.min(a, b), Vec.max(a, b))

        /** Every block from [a] to [b], both included. */
        fun ofBlocks(a: BlockPos, b: BlockPos): Cuboid {
            val low = Vec.min(a.corner, b.corner)
            val high = Vec.max(a.corner, b.corner)
            return Cuboid(low, high + Vec(1.0, 1.0, 1.0))
        }
    }
}

data class Sphere(override val center: Vec, val radius: Double) : Shape {
    init {
        require(radius >= 0) { "radius must not be negative" }
    }

    override val min: Vec get() = center - Vec(radius, radius, radius)

    override val max: Vec get() = center + Vec(radius, radius, radius)

    override val volume: Double get() = 4.0 / 3.0 * PI * radius * radius * radius

    override fun contains(point: Vec) = point.distanceSquared(center) <= radius * radius

    override fun translate(offset: Vec) = copy(center = center + offset)

    // A Fibonacci lattice spreads the points evenly over the surface.
    override fun outline(step: Double): List<Vec> {
        val count = Sampling.count(4 * PI * radius * radius / (step * step))
        if (count == 1) return listOf(center)
        val golden = PI * (3 - sqrt(5.0))
        return (0 until count).map { i ->
            val y = 1 - 2.0 * i / (count - 1)
            val ring = sqrt(1 - y * y)
            val angle = golden * i
            center + Vec(cos(angle) * ring, y, sin(angle) * ring) * radius
        }
    }
}

/** Upright, standing on [base] (the center of its bottom face). */
data class Cylinder(val base: Vec, val radius: Double, val height: Double) : Shape {
    init {
        require(radius >= 0 && height >= 0) { "radius and height must not be negative" }
    }

    override val min: Vec get() = base - Vec(radius, 0.0, radius)

    override val max: Vec get() = base + Vec(radius, height, radius)

    override val volume: Double get() = PI * radius * radius * height

    override val center: Vec get() = base + Vec(0.0, height / 2, 0.0)

    override fun contains(point: Vec): Boolean {
        val dx = point.x - base.x
        val dz = point.z - base.z
        return point.y in base.y..base.y + height && dx * dx + dz * dz <= radius * radius
    }

    override fun translate(offset: Vec) = copy(base = base + offset)

    override fun outline(step: Double): List<Vec> {
        val top = base + Vec(0.0, height, 0.0)
        val sides = listOf(Vec(radius, 0.0, 0.0), Vec(-radius, 0.0, 0.0), Vec(0.0, 0.0, radius), Vec(0.0, 0.0, -radius))
        return Sampling.circle(base, radius, step) + Sampling.circle(top, radius, step) +
            sides.flatMap { Sampling.segment(base + it, top + it, step) }
    }
}

/** A square pyramid standing on [base] (the center of its bottom face), [halfWidth] from center to edge. */
data class Pyramid(val base: Vec, val halfWidth: Double, val height: Double) : Shape {
    init {
        require(halfWidth >= 0 && height > 0) { "halfWidth must not be negative and height must be positive" }
    }

    val apex: Vec get() = base + Vec(0.0, height, 0.0)

    override val min: Vec get() = base - Vec(halfWidth, 0.0, halfWidth)

    override val max: Vec get() = base + Vec(halfWidth, height, halfWidth)

    override val volume: Double get() = (2 * halfWidth) * (2 * halfWidth) * height / 3

    override val center: Vec get() = base + Vec(0.0, height / 4, 0.0)

    override fun contains(point: Vec): Boolean {
        if (point.y !in base.y..base.y + height) return false
        val half = halfWidth * (1 - (point.y - base.y) / height)
        return abs(point.x - base.x) <= half && abs(point.z - base.z) <= half
    }

    override fun translate(offset: Vec) = copy(base = base + offset)

    override fun outline(step: Double): List<Vec> {
        val corners = listOf(Vec(-1.0, 0.0, -1.0), Vec(1.0, 0.0, -1.0), Vec(1.0, 0.0, 1.0), Vec(-1.0, 0.0, 1.0)).map { base + it * halfWidth }
        val baseEdges = corners.zip(corners.drop(1) + corners.first())
        return (baseEdges.flatMap { (a, b) -> Sampling.segment(a, b, step) } + corners.flatMap { Sampling.segment(it, apex, step) }).distinct()
    }
}

/** Everything within [radius] of the segment from [from] to [to]. */
data class Line(val from: Vec, val to: Vec, val radius: Double = 0.5) : Shape {
    init {
        require(radius >= 0) { "radius must not be negative" }
    }

    val length: Double get() = from.distance(to)

    override val min: Vec get() = Vec.min(from, to) - Vec(radius, radius, radius)

    override val max: Vec get() = Vec.max(from, to) + Vec(radius, radius, radius)

    override val volume: Double get() = PI * radius * radius * length + 4.0 / 3.0 * PI * radius * radius * radius

    override val center: Vec get() = (from + to) * 0.5

    override fun contains(point: Vec): Boolean {
        val direction = to - from
        val lengthSquared = direction.lengthSquared
        val t = if (lengthSquared == 0.0) 0.0 else (((point - from) dot direction) / lengthSquared).coerceIn(0.0, 1.0)
        return point.distanceSquared(from + direction * t) <= radius * radius
    }

    override fun translate(offset: Vec) = copy(from = from + offset, to = to + offset)

    override fun outline(step: Double) = Sampling.segment(from, to, step)
}

internal object Sampling {
    fun count(amount: Double): Int = ceil(amount).toInt().coerceAtLeast(1)

    fun segment(from: Vec, to: Vec, step: Double): List<Vec> {
        require(step > 0) { "step must be positive" }
        val parts = count(from.distance(to) / step)
        return (0..parts).map { from + (to - from) * (it.toDouble() / parts) }
    }

    fun circle(center: Vec, radius: Double, step: Double): List<Vec> {
        require(step > 0) { "step must be positive" }
        val parts = count(2 * PI * radius / step)
        return (0 until parts).map {
            val angle = 2 * PI * it / parts
            center + Vec(cos(angle) * radius, 0.0, sin(angle) * radius)
        }
    }
}
