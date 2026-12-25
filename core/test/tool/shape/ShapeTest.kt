package dev.fruxz.ascend.tool.shape

import kotlin.math.PI
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ShapeTest {
    @Test
    fun `a cuboid of blocks contains exactly those blocks`() {
        val cuboid = Cuboid.ofBlocks(BlockPos(2, 0, 0), BlockPos(0, 1, 2))
        assertEquals(18.0, cuboid.volume)
        assertEquals(18, cuboid.blocks().count())
        assertEquals(cuboid.blocks().toSet(), (0..2).flatMap { x -> (0..1).flatMap { y -> (0..2).map { z -> BlockPos(x, y, z) } } }.toSet())
    }

    @Test
    fun `between orders the corners`() {
        assertEquals(Cuboid(Vec.of(0, 0, 0), Vec.of(2, 3, 4)), Cuboid.between(Vec.of(2, 0, 4), Vec.of(0, 3, 0)))
        assertFailsWith<IllegalArgumentException> { Cuboid(Vec.of(1, 0, 0), Vec.of(0, 0, 0)) }
    }

    @Test
    fun `a sphere contains points within its radius`() {
        val sphere = Sphere(Vec.ZERO, 2.0)
        assertTrue(Vec.of(0, 2, 0) in sphere)
        assertFalse(Vec(1.5, 1.5, 0.0) in sphere)
        assertEquals(4.0 / 3.0 * PI * 8, sphere.volume)
    }

    @Test
    fun `sphere outline points lie on the surface`() {
        val sphere = Sphere(Vec.of(5, 5, 5), 3.0)
        assertTrue(sphere.outline(0.5).all { kotlin.math.abs(it.distance(sphere.center) - 3.0) < 1e-9 })
    }

    @Test
    fun `a cylinder ends at its height`() {
        val cylinder = Cylinder(Vec.ZERO, 1.0, 3.0)
        assertTrue(Vec(0.5, 2.9, 0.5) in cylinder)
        assertFalse(Vec(0.0, 3.1, 0.0) in cylinder)
        assertFalse(Vec(0.9, 1.0, 0.9) in cylinder)
    }

    @Test
    fun `a pyramid narrows to its apex`() {
        val pyramid = Pyramid(Vec.ZERO, 2.0, 4.0)
        assertTrue(Vec(1.9, 0.0, 1.9) in pyramid)
        assertFalse(Vec(1.9, 2.0, 0.0) in pyramid)
        assertTrue(Vec(0.9, 2.0, 0.9) in pyramid)
        assertEquals(16.0 * 4 / 3, pyramid.volume)
    }

    @Test
    fun `a line contains points near the segment only`() {
        val line = Line(Vec.ZERO, Vec.of(10, 0, 0), radius = 0.5)
        assertTrue(Vec(5.0, 0.4, 0.0) in line)
        assertFalse(Vec(5.0, 0.6, 0.0) in line)
        assertFalse(Vec(11.0, 0.0, 0.0) in line)
    }

    @Test
    fun `segment outline keeps both ends and the spacing`() {
        val points = Line(Vec.ZERO, Vec.of(2, 0, 0)).outline(0.5)
        assertEquals(5, points.size)
        assertEquals(Vec.ZERO, points.first())
        assertEquals(Vec.of(2, 0, 0), points.last())
    }

    @Test
    fun `translate moves the shape`() {
        val moved = Sphere(Vec.ZERO, 1.0).translate(Vec.of(10, 0, 0))
        assertTrue(Vec.of(10, 0, 0) in moved)
        assertFalse(Vec.ZERO in moved)
    }

    @Test
    fun `cuboid outline lies on its edges`() {
        val cuboid = Cuboid(Vec.ZERO, Vec.of(2, 2, 2))
        val onEdge = { v: Vec -> listOf(v.x, v.y, v.z).count { it == 0.0 || it == 2.0 } >= 2 }
        assertTrue(cuboid.outline(0.5).all(onEdge))
        assertEquals(8 + 12 * 3, cuboid.outline(0.5).size)
    }
}
