package net.barribob.parkour.math

import net.minecraft.util.math.BlockPos
import net.minecraft.util.math.Vec3d
import java.util.concurrent.ThreadLocalRandom
import kotlin.math.cos
import kotlin.math.sin

internal fun Vec3d.withVerticalOffset(amount: Double): Vec3d = add(0.0, amount, 0.0)

internal fun BlockPos.toLowerCornerVector(): Vec3d =
    Vec3d(x.toDouble(), y.toDouble(), z.toDouble())

/** The jump search only turns vectors around the world's vertical axis. */
internal fun Vec3d.rotateAroundY(angleDegrees: Double): Vec3d {
    val radians = Math.toRadians(angleDegrees)
    val cosine = cos(radians)
    val sine = sin(radians)
    return Vec3d(x * cosine + z * sine, y, z * cosine - x * sine)
}

internal fun sampleLine(start: Vec3d, end: Vec3d, pointCount: Int, visit: (Vec3d, Int) -> Unit) {
    if (pointCount <= 0) return
    if (pointCount == 1) {
        visit(start, 0)
        return
    }

    val segment = end.subtract(start)
    for (index in 0 until pointCount) {
        val fraction = index.toDouble() / (pointCount - 1)
        visit(start.add(segment.multiply(fraction)), index)
    }
}

internal fun symmetricNoise(range: Double): Double =
    ThreadLocalRandom.current().nextDouble(-range, range)
