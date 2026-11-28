@file:JvmName("RenderLib")
package at.petrak.hexcasting.client.render

import org.joml.Matrix4f
import at.petrak.hexcasting.api.mod.HexConfig
import at.petrak.hexcasting.api.casting.math.HexPattern
import at.petrak.hexcasting.api.utils.TAU
import at.petrak.hexcasting.client.ClientTickCounter
import net.minecraft.util.ARGB
import net.minecraft.util.Mth
import net.minecraft.world.level.levelgen.SingleThreadedRandomSource
import net.minecraft.world.level.levelgen.synth.SimplexNoise
import net.minecraft.world.phys.Vec2
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

// Original CPU geometry restored independently of the target rendering backend.
val NOISE: SimplexNoise = SimplexNoise(SingleThreadedRandomSource(9001L))

// see the test; perlin noise seems to output almost exclusively between -0.5 and 0.5
// i could probably impl this "properly" with some kind of exponent but it's faster and easier to divide
fun getNoise(x: Double, y: Double, z: Double): Double =
    NOISE.get(x * 0.6, y * 0.6, z * 0.6) / 2.0



fun rotate(vec: Vec2, theta: Float): Vec2 {
    val cos = Mth.cos(theta.toDouble()).toFloat()
    val sin = Mth.sin(theta.toDouble()).toFloat()
    return Vec2(vec.x * cos - vec.y * sin, vec.y * cos + vec.x * sin)
}



fun makeZappy(
    barePoints: List<Vec2>, dupIndices: Set<Int>?, hops: Int, variance: Float, speed: Float, flowIrregular: Float,
    readabilityOffset: Float, lastSegmentLenProportion: Float, seed: Double
): List<Vec2> {
    // Nothing in, nothing out
    if (barePoints.isEmpty()) {
        return emptyList()
    }
    fun zappify(points: List<Vec2>, truncateLast: Boolean): List<Vec2> {
        val scaleVariance = { it: Double -> 1.0.coerceAtMost(8 * (0.5 - abs(0.5 - it))) }
        val zSeed = ClientTickCounter.getTotal().toDouble() * speed
        // Create our output list of zap points
        val zappyPts = ArrayList<Vec2>(points.size * hops)
        zappyPts.add(points[0])
        // For each segment in the original...
        for ((i, pair) in points.zipWithNext().withIndex()) {
            val (src, target) = pair
            val delta = target.add(src.negated())
            // Take hop distance
            val hopDist = Mth.sqrt(src.distanceToSqr(target)) / hops
            // Compute how big the radius of variance should be
            val maxVariance = hopDist * variance

            // for a list of length n, there will be n-1 pairs,
            // and so the last index will be (n-1)-1
            val maxJ = if (truncateLast && i == points.size - 2) {
                (lastSegmentLenProportion * hops.toFloat()).roundToInt()
            } else hops

            for (j in 1..maxJ) {
                val progress = j.toDouble() / (hops + 1)
                // Add the next hop...
                val pos = src.add(delta.scale(progress.toFloat()))
                // as well as some random variance...
                // (We use i, j (segment #, subsegment #) as seeds for the Perlin noise,
                // and zSeed (i.e. time elapsed) to perturb the shape gradually over time)
                val minorPerturb = getNoise(i.toDouble(), j.toDouble(), sin(zSeed)) * flowIrregular
                val theta = (3 * getNoise(
                    i + progress + minorPerturb - zSeed,
                    1337.0,
                    seed
                ) * TAU).toFloat()
                val r = (getNoise(
                    i + progress - zSeed,
                    69420.0,
                    seed
                ) * maxVariance * scaleVariance(progress)).toFloat()
                val randomHop = Vec2(r * Mth.cos(theta.toDouble()).toFloat(), r * Mth.sin(theta.toDouble()).toFloat())
                // Then record the new location.
                zappyPts.add(pos.add(randomHop))

                if (j == hops) {
                    // Finally, we hit the destination, add that too
                    // but we might not hit the destination if we want to stop short
                    zappyPts.add(target)
                }
            }
        }
        return zappyPts
    }

    val points = mutableListOf<Vec2>()
    val daisyChain = mutableListOf<Vec2>()
    return if (dupIndices != null) {
        for ((i, pair) in barePoints.zipWithNext().withIndex()) {
            val (head, tail) = pair
            val tangent = tail.add(head.negated()).scale(readabilityOffset)
            if (i != 0 && dupIndices.contains(i)) {
                daisyChain.add(head.add(tangent))
            } else {
                daisyChain.add(head)
            }
            if (i == barePoints.size - 2) {
                daisyChain.add(tail)
                points.addAll(zappify(daisyChain, true))
            } else if (dupIndices.contains(i + 1)) {
                daisyChain.add(tail.add(tangent.negated()))
                points.addAll(zappify(daisyChain, false))
                daisyChain.clear()
            }
        }
        points
    } else {
        zappify(barePoints, true)
    }
}

fun <T> findDupIndices(pts: Iterable<T>): Set<Int> {
    val dedup = HashMap<T, Int>()
    val found = HashSet<Int>()
    for ((i, pt) in pts.withIndex()) {
        val ix = dedup[pt]
        if (ix != null) {
            found.add(i)
            found.add(ix)
        } else {
            dedup.put(pt, i)
        }
    }
    return found
}



fun screenCol(n: Int): Int {
    return ARGB.color(
        ARGB.alpha(n),
        screen(ARGB.red(n)),
        screen(ARGB.green(n)),
        screen(ARGB.blue(n)),
    )
}

fun screen(n: Int) = (n + 255) / 2
fun dodge(n: Int) = n * 0.9f

/**
 * Return the scale and dots formed by the pattern when centered.
 */
fun getCenteredPattern(pattern: HexPattern, width: Float, height: Float, minSize: Float): Pair<Float, List<Vec2>> {
    // Do two passes: one with a random size to find a good COM and one with the real calculation
    val com1: Vec2 = pattern.getCenter(1f)
    val lines1: List<Vec2> = pattern.toLines(1f, Vec2.ZERO)
    var maxDx = -1f
    var maxDy = -1f
    for (dot in lines1) {
        val dx = Mth.abs(dot.x - com1.x)
        if (dx > maxDx) {
            maxDx = dx
        }
        val dy = Mth.abs(dot.y - com1.y)
        if (dy > maxDy) {
            maxDy = dy
        }
    }
    val scale =
        min(minSize, min(width / 3f / maxDx, height / 3f / maxDy))
    val com2: Vec2 = pattern.getCenter(scale)
    val lines2: List<Vec2> = pattern.toLines(scale, com2.negated())
    return scale to lines2
}


const val CAP_THETA = 180f / 10f
const val DEFAULT_READABILITY_OFFSET = 0.2f
const val DEFAULT_LAST_SEGMENT_LEN_PROP = 0.8f


fun drawLineSeq(
    mat: Matrix4f,
    points: List<Vec2>,
    width: Float,
    tail: Int,
    head: Int,
    vcHelper: VCDrawHelper
) {
    if (points.size <= 1) return

    val r1 = ARGB.red(tail).toFloat()
    val g1 = ARGB.green(tail).toFloat()
    val b1 = ARGB.blue(tail).toFloat()
    val a = ARGB.alpha(tail)
    val a1 = a.toFloat()
    val headSource = if (vcHelper.isControlDown() != vcHelper.ctrlTogglesOffStrokeOrder())
        head
    else
        tail
    val r2 = ARGB.red(headSource).toFloat()
    val g2 = ARGB.green(headSource).toFloat()
    val b2 = ARGB.blue(headSource).toFloat()
    val a2 = ARGB.alpha(headSource).toFloat()

    var vc = vcHelper.vcSetupAndSupply(PatternMesh.Mode.TRIANGLES)

    val n = points.size
    val joinAngles = FloatArray(n)
    val joinOffsets = FloatArray(n)
    for (i in 2 until n) {
        val p0 = points[i - 2]
        val p1 = points[i - 1]
        val p2 = points[i]
        val prev = p1.add(p0.negated())
        val next = p2.add(p1.negated())
        val angle =
            Mth.atan2((prev.x * next.y - prev.y * next.x).toDouble(), (prev.x * next.x + prev.y * next.y).toDouble())
                .toFloat()
        joinAngles[i - 1] = angle
        val clamp = prev.length().coerceAtMost(next.length()) / (width * 0.5f)
        joinOffsets[i - 1] = Mth.clamp(Mth.sin(angle.toDouble()).toFloat() / (1 + Mth.cos(angle.toDouble()).toFloat()), -clamp, clamp)
    }

    for (i in 0 until points.size - 1) {
        val p1 = points[i]
        val p2 = points[i + 1]
        // https://github.com/not-fl3/macroquad/blob/master/src/shapes.rs#L163
        // GuiComponent::innerFill line 52
        // fedor have useful variable names challenge (99% can't beat)
        val tangent = p2.add(p1.negated()).normalized().scale(width * 0.5f)
        val normal = Vec2(-tangent.y, tangent.x)

        fun color(time: Float): Int =
            ARGB.color(Mth.lerp(time, a1, a2).toInt(), Mth.lerp(time, r1, r2).toInt(),
                Mth.lerp(time, g1, g2).toInt(), Mth.lerp(time, b1, b2).toInt())

        val color1 = color(i.toFloat() / n)
        val color2 = color((i + 1f) / n)
        val jlow = joinOffsets[i]
        val jhigh = joinOffsets[i + 1]
        // Draw the line segment as a hexagon, sort of
        // I can't imagine what the hell alwinfy is up to but this is implementing what TRIANGLE_FAN does
        // using normal triangles so we can send the entire segment to the buffer at once
        val p1Down = p1.add(tangent.scale(Math.max(0f, jlow))).add(normal)
        val p1Up = p1.add(tangent.scale(Math.max(0f, -jlow))).add(normal.negated())
        val p2Down = p2.add(tangent.scale(Math.max(0f, jhigh)).negated()).add(normal)
        val p2Up = p2.add(tangent.scale(Math.max(0f, -jhigh)).negated()).add(normal.negated())

        vcHelper.vertex(vc, color1, p1Down, mat)
        vcHelper.vertex(vc, color1, p1, mat)
        vcHelper.vertex(vc, color1, p1Up, mat)

        vcHelper.vertex(vc, color1, p1Down, mat)
        vcHelper.vertex(vc, color1, p1Up, mat)
        vcHelper.vertex(vc, color2, p2Up, mat)

        vcHelper.vertex(vc, color1, p1Down, mat)
        vcHelper.vertex(vc, color2, p2Up, mat)
        vcHelper.vertex(vc, color2, p2, mat)

        vcHelper.vertex(vc, color1, p1Down, mat)
        vcHelper.vertex(vc, color2, p2, mat)
        vcHelper.vertex(vc, color2, p2Down, mat)

        if (i > 0) {
            // Draw the connector to the next line segment
            val sangle = joinAngles[i]
            val angle = Math.abs(sangle)
            val rnormal = normal.negated()
            val joinSteps = Mth.ceil(angle * 180 / (CAP_THETA * Mth.PI))
            if (joinSteps < 1) {
                continue
            }

            if (sangle < 0) {
                var prevVert = Vec2(p1.x - rnormal.x, p1.y - rnormal.y)
                for (j in 1..joinSteps) {
                    val fan = rotate(rnormal, -sangle * (j.toFloat() / joinSteps))
                    val fanShift = Vec2(p1.x - fan.x, p1.y - fan.y)

                    vcHelper.vertex(vc, color1, p1, mat)
                    vcHelper.vertex(vc, color1, prevVert, mat)
                    vcHelper.vertex(vc, color1, fanShift, mat)
                    prevVert = fanShift
                }
            } else {
                val startFan = rotate(normal, -sangle)
                var prevVert = Vec2(p1.x - startFan.x, p1.y - startFan.y)
                for (j in joinSteps - 1 downTo 0) {
                    val fan = rotate(normal, -sangle * (j.toFloat() / joinSteps))
                    val fanShift = Vec2(p1.x - fan.x, p1.y - fan.y)

                    vcHelper.vertex(vc, color1, p1, mat)
                    vcHelper.vertex(vc, color1, prevVert, mat)
                    vcHelper.vertex(vc, color1, fanShift, mat)
                    prevVert = fanShift
                }
            }
        }
    }
    vcHelper.vcEndDrawer(vc)

    fun drawCaps(color: Int, point: Vec2, prev: Vec2) {
        val tangent = point.add(prev.negated()).normalized().scale(0.5f * width)
        val normal = Vec2(-tangent.y, tangent.x)
        val joinSteps = Mth.ceil(180f / CAP_THETA)
        vc = vcHelper.vcSetupAndSupply(PatternMesh.Mode.TRIANGLE_FAN)
        vcHelper.vertex(vc, color, point, mat)
        for (j in joinSteps downTo 0) {
            val fan = rotate(normal, -Mth.PI * (j.toFloat() / joinSteps))
            vcHelper.vertex(vc, color, Vec2(point.x + fan.x, point.y + fan.y), mat)
        }
        vcHelper.vcEndDrawer(vc)
    }
    drawCaps(ARGB.color(a1.toInt(), r1.toInt(), g1.toInt(), b1.toInt()), points[0], points[1])
    drawCaps(ARGB.color(a2.toInt(), r2.toInt(), g2.toInt(), b2.toInt()), points[n - 1], points[n - 2])
}


fun drawSpot(mat: Matrix4f, point: Vec2, radius: Float, color: Int, vcHelper: VCDrawHelper) {
    var vc = vcHelper.vcSetupAndSupply(PatternMesh.Mode.TRIANGLE_FAN);
    vcHelper.vertex(vc, color, point, mat)

    // https://github.com/not-fl3/macroquad/blob/master/src/shapes.rs#L98
    // yes they are gonna be little hexagons fite me
    val fracOfCircle = 6
    // run 0 AND last; this way the circle closes
    for (i in 0..fracOfCircle) {
        val theta = i.toFloat() / fracOfCircle * TAU.toFloat()
        val rx = Mth.cos(theta.toDouble()).toFloat() * radius + point.x
        val ry = Mth.sin(theta.toDouble()).toFloat() * radius + point.y
        vcHelper.vertex(vc, color, Vec2(rx, ry), mat)
    }

    vcHelper.vcEndDrawer(vc)
}


fun drawPatternFromPoints(
    mat: Matrix4f,
    points: List<Vec2>,
    dupIndices: Set<Int>?,
    drawLast: Boolean,
    tail: Int,
    head: Int,
    flowIrregular: Float,
    readabilityOffset: Float,
    lastSegmentLenProportion: Float,
    seed: Double,
    mesh: PatternMesh,
    controlDown: Boolean,
    inverted: Boolean
) {
    val zappyPts = makeZappy(points, dupIndices, 10, 2.5f, 0.1f, flowIrregular, readabilityOffset, lastSegmentLenProportion, seed)
    val nodes = if (drawLast) {
        points
    } else {
        points.dropLast(1)
    }
    drawLineSeq(mat, zappyPts, 5f, tail, head, VCDrawHelper.Basic(mesh, 0f, controlDown, inverted))
    drawLineSeq(mat, zappyPts, 2f, screenCol(tail), screenCol(head), VCDrawHelper.Basic(mesh, 1f, controlDown, inverted))
    for (node in nodes) {
        val color = ARGB.color(ARGB.alpha(head), dodge(ARGB.red(head)).toInt(), dodge(ARGB.green(head)).toInt(), dodge(ARGB.blue(head)).toInt())
        drawSpot(mat, node, 2f, color, VCDrawHelper.Basic(mesh, 1f, controlDown, inverted))
    }
}
