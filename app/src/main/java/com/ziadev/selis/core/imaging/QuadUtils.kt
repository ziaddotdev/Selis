package com.ziadev.selis.core.imaging

import com.ziadev.selis.core.model.PointF2
import kotlin.math.hypot
import kotlin.math.max

object QuadUtils {

    val DEFAULT_QUAD: List<PointF2> = listOf(
        PointF2(0.08f, 0.08f),
        PointF2(0.92f, 0.08f),
        PointF2(0.92f, 0.92f),
        PointF2(0.08f, 0.92f)
    )

    val ID_CARD_RATIO = 85.6f / 54f // 1.585f

    /** Orders 4 points as: top-left, top-right, bottom-right, bottom-left using sum & diff */
    fun orderCorners(points: List<PointF2>): List<PointF2> {
        if (points.size != 4) return DEFAULT_QUAD
        val tl = points.minByOrNull { it.x + it.y } ?: points[0]
        val br = points.maxByOrNull { it.x + it.y } ?: points[2]
        val tr = points.minByOrNull { it.y - it.x } ?: points[1]
        val bl = points.maxByOrNull { it.y - it.x } ?: points[3]
        return listOf(tl, tr, br, bl)
    }

    private fun cross(a: PointF2, b: PointF2, c: PointF2): Float {
        return (b.x - a.x) * (c.y - a.y) - (b.y - a.y) * (c.x - a.x)
    }

    private fun segmentsIntersect(a: PointF2, b: PointF2, c: PointF2, d: PointF2): Boolean {
        val d1 = cross(a, b, c)
        val d2 = cross(a, b, d)
        val d3 = cross(c, d, a)
        val d4 = cross(c, d, b)
        return ((d1 > 0 && d2 < 0) || (d1 < 0 && d2 > 0)) &&
            ((d3 > 0 && d4 < 0) || (d3 < 0 && d4 > 0))
    }

    fun isSelfIntersecting(quad: List<PointF2>): Boolean {
        if (quad.size != 4) return true
        return segmentsIntersect(quad[0], quad[1], quad[2], quad[3]) ||
            segmentsIntersect(quad[1], quad[2], quad[3], quad[0])
    }

    fun fixSelfIntersection(quad: List<PointF2>): List<PointF2> {
        if (quad.size != 4) return DEFAULT_QUAD
        val ordered = orderCorners(quad)
        if (!isSelfIntersecting(ordered)) return ordered
        val swap23 = listOf(ordered[0], ordered[1], ordered[3], ordered[2])
        if (!isSelfIntersecting(swap23)) return swap23
        val swap12 = listOf(ordered[0], ordered[2], ordered[1], ordered[3])
        return if (!isSelfIntersecting(swap12)) swap12 else DEFAULT_QUAD
    }

    /** Longest horizontal edge and longest vertical edge, clamped to [100, originalSize] */
    fun outputSize(quad: List<PointF2>, imageWidth: Int, imageHeight: Int): Pair<Int, Int> {
        val q = fixSelfIntersection(quad)
        val wTop = hypot((q[1].x - q[0].x) * imageWidth, (q[1].y - q[0].y) * imageHeight)
        val wBottom = hypot((q[2].x - q[3].x) * imageWidth, (q[2].y - q[3].y) * imageHeight)
        val hLeft = hypot((q[3].x - q[0].x) * imageWidth, (q[3].y - q[0].y) * imageHeight)
        val hRight = hypot((q[2].x - q[1].x) * imageWidth, (q[2].y - q[1].y) * imageHeight)
        val outW = max(wTop, wBottom).toInt().coerceIn(100, max(100, imageWidth))
        val outH = max(hLeft, hRight).toInt().coerceIn(100, max(100, imageHeight))
        return outW to outH
    }

    fun toFlatList(quad: List<PointF2>): List<Float> =
        quad.flatMap { listOf(it.x.coerceIn(0f, 1f), it.y.coerceIn(0f, 1f)) }

    fun fromFlatList(flat: List<Float>?): List<PointF2> {
        if (flat == null || flat.size != 8) return DEFAULT_QUAD
        return listOf(
            PointF2(flat[0].coerceIn(0f, 1f), flat[1].coerceIn(0f, 1f)),
            PointF2(flat[2].coerceIn(0f, 1f), flat[3].coerceIn(0f, 1f)),
            PointF2(flat[4].coerceIn(0f, 1f), flat[5].coerceIn(0f, 1f)),
            PointF2(flat[6].coerceIn(0f, 1f), flat[7].coerceIn(0f, 1f))
        )
    }
}
