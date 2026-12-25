package dev.fruxz.ascend.tool.shape

import kotlin.math.floor
import kotlin.math.sqrt

/** An immutable point or offset; unlike mutable vector types it is safe to share. */
data class Vec(val x: Double, val y: Double, val z: Double) {
    operator fun plus(other: Vec) = Vec(x + other.x, y + other.y, z + other.z)

    operator fun minus(other: Vec) = Vec(x - other.x, y - other.y, z - other.z)

    operator fun times(factor: Double) = Vec(x * factor, y * factor, z * factor)

    infix fun dot(other: Vec) = x * other.x + y * other.y + z * other.z

    val lengthSquared: Double get() = this dot this

    val length: Double get() = sqrt(lengthSquared)

    fun distanceSquared(other: Vec) = (this - other).lengthSquared

    fun distance(other: Vec) = sqrt(distanceSquared(other))

    val block: BlockPos get() = BlockPos(floor(x).toInt(), floor(y).toInt(), floor(z).toInt())

    companion object {
        val ZERO = Vec(0.0, 0.0, 0.0)

        fun of(x: Number, y: Number, z: Number) = Vec(x.toDouble(), y.toDouble(), z.toDouble())

        fun min(a: Vec, b: Vec) = Vec(minOf(a.x, b.x), minOf(a.y, b.y), minOf(a.z, b.z))

        fun max(a: Vec, b: Vec) = Vec(maxOf(a.x, b.x), maxOf(a.y, b.y), maxOf(a.z, b.z))
    }
}

data class BlockPos(val x: Int, val y: Int, val z: Int) {
    val corner: Vec get() = Vec.of(x, y, z)

    val center: Vec get() = Vec(x + 0.5, y + 0.5, z + 0.5)
}
