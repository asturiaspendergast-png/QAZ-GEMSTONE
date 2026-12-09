package com.example.qaz.core

import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.roundToInt

enum class BounceWallEdge {
    NONE,
    LEFT,
    RIGHT,
    TOP,
    BOTTOM,
}

data class SlingshotCharge(
    val powerPercent: Int = 0,
    val launchVxPxPerSec: Float = 0f,
    val launchVyPxPerSec: Float = 0f,
    val stretchScaleX: Float = 1f,
    val stretchScaleY: Float = 1f,
    val aimAngleDeg: Float = 0f,
    val pullDistancePx: Float = 0f,
) {
    val formattedMeter: String
        get() = "%02d".format(powerPercent.coerceIn(0, 100))
}

data class BubblePhysicsState(
    val xPx: Float = 0f,
    val yPx: Float = 0f,
    val vxPxPerSec: Float = 0f,
    val vyPxPerSec: Float = 0f,
    val wallBounces: Int = 0,
    val lastBounceEdge: BounceWallEdge = BounceWallEdge.NONE,
    val isMoving: Boolean = false,
)

/**
 * Pure 2D elastic slingshot and wall-bounce physics engine for the QAZ Companion
 * floating bubble and the Android-style Easter Egg Screensaver mode.
 */
object QazBubblePhysicsEngine {

    const val MIN_LAUNCH_SPEED_PX = 240f
    const val MAX_LAUNCH_SPEED_PX = 2650f
    const val STOP_SPEED_THRESHOLD_PX = 38f
    const val SCREENSAVER_MIN_CRUISE_PX = 260f

    fun calculateSlingshotCharge(
        pullDxPx: Float,
        pullDyPx: Float,
        maxPullPx: Float = 220f,
    ): SlingshotCharge {
        val safeMaxPull = maxPullPx.coerceAtLeast(40f)
        val dist = hypot(pullDxPx.toDouble(), pullDyPx.toDouble()).toFloat()
        if (dist < 4f) {
            return SlingshotCharge(pullDistancePx = dist)
        }
        val ratio = (dist / safeMaxPull).coerceIn(0f, 1f)
        val power = (ratio * 100f).roundToInt().coerceIn(0, 100)
        // Shoot opposite to the pull-back vector
        val dirX = -pullDxPx / dist
        val dirY = -pullDyPx / dist
        val speed = if (power == 0) 0f else {
            MIN_LAUNCH_SPEED_PX + (MAX_LAUNCH_SPEED_PX - MIN_LAUNCH_SPEED_PX) * (ratio * (0.45f + 0.55f * ratio))
        }
        val angleDeg = Math.toDegrees(atan2(dirY.toDouble(), dirX.toDouble())).toFloat()
        val stretch = 1f + 0.34f * ratio
        val squash = 1f - 0.18f * ratio
        return SlingshotCharge(
            powerPercent = power,
            launchVxPxPerSec = dirX * speed,
            launchVyPxPerSec = dirY * speed,
            stretchScaleX = stretch,
            stretchScaleY = squash,
            aimAngleDeg = angleDeg,
            pullDistancePx = dist,
        )
    }

    fun stepBouncePhysics(
        state: BubblePhysicsState,
        dtSec: Float,
        boundsWidthPx: Float,
        boundsHeightPx: Float,
        bubbleSizePx: Float,
        edgeMarginPx: Float = 12f,
        perpetualScreensaver: Boolean = false,
        restitution: Float = 0.88f,
        dragPerSec: Float = 0.52f,
    ): BubblePhysicsState {
        val dt = dtSec.coerceIn(0.001f, 0.05f)
        val minX = edgeMarginPx
        val minY = edgeMarginPx
        val maxX = (boundsWidthPx - bubbleSizePx - edgeMarginPx).coerceAtLeast(minX)
        val maxY = (boundsHeightPx - bubbleSizePx - edgeMarginPx).coerceAtLeast(minY)

        var nextX = state.xPx + state.vxPxPerSec * dt
        var nextY = state.yPx + state.vyPxPerSec * dt
        var nextVx = state.vxPxPerSec
        var nextVy = state.vyPxPerSec
        var bounces = state.wallBounces
        var hitEdge = BounceWallEdge.NONE
        val bounceFactor = if (perpetualScreensaver) 0.99f else restitution.coerceIn(0.4f, 1.0f)

        if (nextX <= minX) {
            nextX = minX
            if (nextVx < 0f) {
                nextVx = -nextVx * bounceFactor
                bounces++
                hitEdge = BounceWallEdge.LEFT
            }
        } else if (nextX >= maxX) {
            nextX = maxX
            if (nextVx > 0f) {
                nextVx = -nextVx * bounceFactor
                bounces++
                hitEdge = BounceWallEdge.RIGHT
            }
        }

        if (nextY <= minY) {
            nextY = minY
            if (nextVy < 0f) {
                nextVy = -nextVy * bounceFactor
                bounces++
                hitEdge = BounceWallEdge.TOP
            }
        } else if (nextY >= maxY) {
            nextY = maxY
            if (nextVy > 0f) {
                nextVy = -nextVy * bounceFactor
                bounces++
                hitEdge = BounceWallEdge.BOTTOM
            }
        }

        val damping = if (perpetualScreensaver) {
            (1f - 0.04f * dt).coerceIn(0.95f, 1f)
        } else {
            (1f - dragPerSec * dt).coerceIn(0.7f, 1f)
        }
        nextVx *= damping
        nextVy *= damping

        val speed = hypot(nextVx.toDouble(), nextVy.toDouble()).toFloat()
        if (perpetualScreensaver) {
            if (speed in 0.1f..SCREENSAVER_MIN_CRUISE_PX) {
                val scale = SCREENSAVER_MIN_CRUISE_PX / speed
                nextVx *= scale
                nextVy *= scale
            } else if (speed < 0.1f) {
                nextVx = SCREENSAVER_MIN_CRUISE_PX * 0.78f
                nextVy = -SCREENSAVER_MIN_CRUISE_PX * 0.62f
            }
            return BubblePhysicsState(
                xPx = nextX,
                yPx = nextY,
                vxPxPerSec = nextVx,
                vyPxPerSec = nextVy,
                wallBounces = bounces,
                lastBounceEdge = hitEdge,
                isMoving = true,
            )
        }

        val stillMoving = speed > STOP_SPEED_THRESHOLD_PX
        return BubblePhysicsState(
            xPx = nextX,
            yPx = nextY,
            vxPxPerSec = if (stillMoving) nextVx else 0f,
            vyPxPerSec = if (stillMoving) nextVy else 0f,
            wallBounces = bounces,
            lastBounceEdge = hitEdge,
            isMoving = stillMoving,
        )
    }

    fun fractionToPositionPx(
        xFrac: Float,
        yFrac: Float,
        boundsWidthPx: Float,
        boundsHeightPx: Float,
        bubbleSizePx: Float,
        edgeMarginPx: Float = 14f,
    ): Pair<Float, Float> {
        val minX = edgeMarginPx
        val minY = edgeMarginPx
        val maxX = (boundsWidthPx - bubbleSizePx - edgeMarginPx).coerceAtLeast(minX)
        val maxY = (boundsHeightPx - bubbleSizePx - edgeMarginPx).coerceAtLeast(minY)
        val x = minX + (maxX - minX) * xFrac.coerceIn(0f, 1f)
        val y = minY + (maxY - minY) * yFrac.coerceIn(0f, 1f)
        return x to y
    }

    fun positionPxToFraction(
        xPx: Float,
        yPx: Float,
        boundsWidthPx: Float,
        boundsHeightPx: Float,
        bubbleSizePx: Float,
        edgeMarginPx: Float = 14f,
    ): Pair<Float, Float> {
        val minX = edgeMarginPx
        val minY = edgeMarginPx
        val maxX = (boundsWidthPx - bubbleSizePx - edgeMarginPx).coerceAtLeast(minX)
        val maxY = (boundsHeightPx - bubbleSizePx - edgeMarginPx).coerceAtLeast(minY)
        val spanX = (maxX - minX).coerceAtLeast(1f)
        val spanY = (maxY - minY).coerceAtLeast(1f)
        return ((xPx - minX) / spanX).coerceIn(0f, 1f) to ((yPx - minY) / spanY).coerceIn(0f, 1f)
    }
}
