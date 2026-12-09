package com.example.qaz.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.qaz.core.BounceWallEdge
import com.example.qaz.core.BubblePhysicsState
import com.example.qaz.core.QazBubblePhysicsEngine
import com.example.qaz.core.SlingshotCharge
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.QazAmber
import com.example.ui.theme.QazCoral
import com.example.ui.theme.QazCyan
import com.example.ui.theme.QazEmerald
import com.example.ui.theme.QazMagenta
import com.example.ui.theme.QazSurface
import com.example.ui.theme.QazTerminalBg
import kotlinx.coroutines.delay
import kotlin.math.hypot
import kotlin.math.roundToInt

/**
 * Interactive QAZ Companion bubble arena layered over the desktop:
 * - Tap to open QAZ Companion.
 * - Lock toggle pins the bubble to its placed position (defaults to lower right).
 * - When unlocked: drag freely to reposition (flick to bounce), OR hold & pull back
 *   to stretch QAZ's icon with a 00..100 mini power meter and shoot her bouncing off screen walls.
 */
@Composable
fun QazMovableCompanionBubbleArena(
    locked: Boolean,
    savedXFrac: Float,
    savedYFrac: Float,
    onOpenCompanion: () -> Unit,
    onToggleLock: () -> Unit,
    onSavePosition: (Float, Float) -> Unit,
    onBounceImpact: (Int) -> Unit,
    modifier: Modifier = Modifier,
    mascotConfig: com.example.qaz.model.QazFloatingMascotConfig = com.example.qaz.model.QazFloatingMascotConfig(locked = locked),
    reduceMotionActive: Boolean = false,
    batterySaverActive: Boolean = false,
    onFourTapHiddenGems: () -> Unit = {},
    companionMood: com.example.qaz.companion.QazMoodState = com.example.qaz.companion.QazMoodState.NEUTRAL,
) {
    val density = LocalDensity.current
    val bubbleSizeDp = 56.dp
    val bubbleSizePx = with(density) { bubbleSizeDp.toPx() }
    val edgeMarginPx = with(density) { 14.dp.toPx() }
    val maxPullPx = with(density) { 130.dp.toPx() }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val boundsWidthPx = with(density) { maxWidth.toPx() }.coerceAtLeast(bubbleSizePx + edgeMarginPx * 2)
        val boundsHeightPx = with(density) { maxHeight.toPx() }.coerceAtLeast(bubbleSizePx + edgeMarginPx * 2)

        var physics by remember {
            val (initX, initY) = QazBubblePhysicsEngine.fractionToPositionPx(
                xFrac = savedXFrac,
                yFrac = savedYFrac,
                boundsWidthPx = boundsWidthPx,
                boundsHeightPx = boundsHeightPx,
                bubbleSizePx = bubbleSizePx,
                edgeMarginPx = edgeMarginPx,
            )
            mutableStateOf(BubblePhysicsState(xPx = initX, yPx = initY))
        }
        var isDragging by remember { mutableStateOf(false) }
        var isSlingshotCharging by remember { mutableStateOf(false) }
        var slingshotAnchorPx by remember { mutableStateOf(Offset.Zero) }
        var slingshotPullDelta by remember { mutableStateOf(Offset.Zero) }
        var lastFlashEdge by remember { mutableStateOf(BounceWallEdge.NONE) }
        var lastFlashTimeMs by remember { mutableLongStateOf(0L) }
        var lastLaunchPower by remember { mutableStateOf(50) }
        var activeSparks by remember { mutableStateOf<List<com.example.qaz.companion.OrbSparkParticle>>(emptyList()) }
        var lastSparkBurstAtMs by remember { mutableLongStateOf(0L) }
        var nextSparkId by remember { mutableStateOf(0) }
        val fourTapDetector = remember {
            com.example.qaz.companion.FourTapOrbGestureDetector(requiredTaps = 4, maxWindowMs = 1400L)
        }
        val currentOnFourTapHiddenGems by rememberUpdatedState(onFourTapHiddenGems)

        val currentLocked by rememberUpdatedState(locked)
        val currentBoundsW by rememberUpdatedState(boundsWidthPx)
        val currentBoundsH by rememberUpdatedState(boundsHeightPx)
        val currentOnSavePos by rememberUpdatedState(onSavePosition)
        val currentOnBounce by rememberUpdatedState(onBounceImpact)
        val currentMascotConfig by rememberUpdatedState(
            mascotConfig.copy(
                locked = locked,
                reduceMotionActive = reduceMotionActive,
                batterySaverActive = batterySaverActive,
            )
        )
        val lifecycleOwner = LocalLifecycleOwner.current

        DisposableEffect(lifecycleOwner) {
            val observer = LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                    val wasActive = isDragging || isSlingshotCharging || physics.isMoving
                    isDragging = false
                    isSlingshotCharging = false
                    slingshotPullDelta = Offset.Zero
                    if (physics.isMoving) {
                        physics = physics.copy(vxPxPerSec = 0f, vyPxPerSec = 0f, isMoving = false)
                    }
                    if (wasActive) {
                        val (fx, fy) = QazBubblePhysicsEngine.positionPxToFraction(
                            xPx = physics.xPx,
                            yPx = physics.yPx,
                            boundsWidthPx = currentBoundsW,
                            boundsHeightPx = currentBoundsH,
                            bubbleSizePx = bubbleSizePx,
                            edgeMarginPx = edgeMarginPx,
                        )
                        currentOnSavePos(fx, fy)
                    }
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
        }

        // Sync saved position when idle and not moving/dragging, or re-clamp if bounds shrunk
        LaunchedEffect(savedXFrac, savedYFrac, boundsWidthPx, boundsHeightPx, locked) {
            if (!physics.isMoving && !isDragging && !isSlingshotCharging) {
                val (nx, ny) = QazBubblePhysicsEngine.fractionToPositionPx(
                    xFrac = savedXFrac,
                    yFrac = savedYFrac,
                    boundsWidthPx = boundsWidthPx,
                    boundsHeightPx = boundsHeightPx,
                    bubbleSizePx = bubbleSizePx,
                    edgeMarginPx = edgeMarginPx,
                )
                physics = physics.copy(xPx = nx, yPx = ny)
            } else {
                val (cx, cy) = com.example.qaz.model.QazFloatingMascotController.clampToSafeBounds(
                    xPx = physics.xPx,
                    yPx = physics.yPx,
                    boundsWidthPx = boundsWidthPx,
                    boundsHeightPx = boundsHeightPx,
                    bubbleSizePx = bubbleSizePx,
                    safeMarginPx = edgeMarginPx,
                )
                if (cx != physics.xPx || cy != physics.yPx) {
                    physics = physics.copy(xPx = cx, yPx = cy)
                }
            }
        }

        // Elastic wall-bounce integration loop (damped reflection settling to rest; stops immediately under Reduced Motion / Battery Saver)
        LaunchedEffect(physics.isMoving, reduceMotionActive, batterySaverActive) {
            if (!physics.isMoving) return@LaunchedEffect
            if (reduceMotionActive || batterySaverActive) {
                activeSparks = emptyList()
                val settled = com.example.qaz.model.QazFloatingMascotController.stepDampedBounce(
                    state = physics,
                    dtSec = 0.016f,
                    boundsWidthPx = currentBoundsW,
                    boundsHeightPx = currentBoundsH,
                    bubbleSizePx = bubbleSizePx,
                    safeMarginPx = edgeMarginPx,
                    config = currentMascotConfig.copy(reduceMotionActive = true, batterySaverActive = batterySaverActive),
                )
                physics = settled
                val (fx, fy) = QazBubblePhysicsEngine.positionPxToFraction(
                    xPx = settled.xPx,
                    yPx = settled.yPx,
                    boundsWidthPx = currentBoundsW,
                    boundsHeightPx = currentBoundsH,
                    bubbleSizePx = bubbleSizePx,
                    edgeMarginPx = edgeMarginPx,
                )
                currentOnSavePos(fx, fy)
                return@LaunchedEffect
            }
            var prevNanos = 0L
            while (physics.isMoving) {
                withFrameNanos { nanos ->
                    if (prevNanos != 0L) {
                        val dt = ((nanos - prevNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                        val next = com.example.qaz.model.QazFloatingMascotController.stepDampedBounce(
                            state = physics,
                            dtSec = dt,
                            boundsWidthPx = currentBoundsW,
                            boundsHeightPx = currentBoundsH,
                            bubbleSizePx = bubbleSizePx,
                            safeMarginPx = edgeMarginPx,
                            config = currentMascotConfig,
                        )
                        val dtMs = (dt * 1000f).roundToInt().toLong().coerceAtLeast(1L)
                        var updatedSparks = activeSparks.mapNotNull { spark ->
                            val rem = spark.remainingMs - dtMs
                            if (rem <= 0L) null
                            else spark.copy(
                                xPx = spark.xPx + spark.vxPxPerSec * dt,
                                yPx = spark.yPx + spark.vyPxPerSec * dt,
                                remainingMs = rem,
                            )
                        }
                        if (next.lastBounceEdge != BounceWallEdge.NONE) {
                            val nowMs = System.currentTimeMillis()
                            lastFlashEdge = next.lastBounceEdge
                            lastFlashTimeMs = nowMs
                            currentOnBounce(lastLaunchPower)
                            if (nowMs - lastSparkBurstAtMs >= 160L) {
                                lastSparkBurstAtMs = nowMs
                                val edgeHex = when (next.lastBounceEdge) {
                                    BounceWallEdge.LEFT -> 0xFF2EE8FFL
                                    BounceWallEdge.RIGHT -> 0xFFFF3DA5L
                                    BounceWallEdge.TOP -> 0xFF39E5B6L
                                    BounceWallEdge.BOTTOM -> 0xFFFFB648L
                                    BounceWallEdge.NONE -> companionMood.auraColorHex
                                }
                                val cx = next.xPx + bubbleSizePx / 2f
                                val cy = next.yPx + bubbleSizePx / 2f
                                val dirs = listOf(
                                    -140f to -140f,
                                    140f to -140f,
                                    -140f to 140f,
                                    140f to 140f,
                                )
                                val fresh = dirs.mapIndexed { idx, (vx, vy) ->
                                    nextSparkId += 1
                                    com.example.qaz.companion.OrbSparkParticle(
                                        id = nextSparkId + idx,
                                        xPx = cx,
                                        yPx = cy,
                                        vxPxPerSec = vx,
                                        vyPxPerSec = vy,
                                        colorHex = edgeHex,
                                        remainingMs = 260L,
                                    )
                                }
                                updatedSparks = (updatedSparks + fresh).takeLast(8)
                            }
                        }
                        activeSparks = updatedSparks
                        physics = next
                        if (!next.isMoving) {
                            activeSparks = emptyList()
                            val (fx, fy) = QazBubblePhysicsEngine.positionPxToFraction(
                                xPx = next.xPx,
                                yPx = next.yPx,
                                boundsWidthPx = currentBoundsW,
                                boundsHeightPx = currentBoundsH,
                                bubbleSizePx = bubbleSizePx,
                                edgeMarginPx = edgeMarginPx,
                            )
                            currentOnSavePos(fx, fy)
                        }
                    }
                    prevNanos = nanos
                }
            }
        }

        LaunchedEffect(lastFlashTimeMs) {
            if (lastFlashEdge != BounceWallEdge.NONE) {
                delay(260L)
                lastFlashEdge = BounceWallEdge.NONE
            }
        }

        val charge: SlingshotCharge = remember(isSlingshotCharging, slingshotPullDelta, maxPullPx) {
            if (!isSlingshotCharging) SlingshotCharge()
            else QazBubblePhysicsEngine.calculateSlingshotCharge(
                pullDxPx = slingshotPullDelta.x,
                pullDyPx = slingshotPullDelta.y,
                maxPullPx = maxPullPx,
            )
        }

        // Wall-impact edge flash + slingshot elastic band vector overlay
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (lastFlashEdge != BounceWallEdge.NONE && !reduceMotionActive && !batterySaverActive) {
                val strokeW = 10.dp.toPx()
                when (lastFlashEdge) {
                    BounceWallEdge.LEFT -> drawLine(QazCyan, Offset(0f, 0f), Offset(0f, size.height), strokeWidth = strokeW)
                    BounceWallEdge.RIGHT -> drawLine(QazMagenta, Offset(size.width, 0f), Offset(size.width, size.height), strokeWidth = strokeW)
                    BounceWallEdge.TOP -> drawLine(QazEmerald, Offset(0f, 0f), Offset(size.width, 0f), strokeWidth = strokeW)
                    BounceWallEdge.BOTTOM -> drawLine(QazAmber, Offset(0f, size.height), Offset(size.width, size.height), strokeWidth = strokeW)
                    BounceWallEdge.NONE -> Unit
                }
            }

            if (!reduceMotionActive && !batterySaverActive && activeSparks.isNotEmpty()) {
                val sparkRadius = 3.5.dp.toPx()
                activeSparks.forEach { spark ->
                    val alpha = (spark.remainingMs / 260f).coerceIn(0.15f, 1f)
                    drawCircle(
                        color = Color(spark.colorHex).copy(alpha = alpha),
                        radius = sparkRadius,
                        center = Offset(spark.xPx, spark.yPx),
                    )
                }
            }

            if (isSlingshotCharging && charge.pullDistancePx >= 6f) {
                val half = bubbleSizePx / 2f
                val anchorCenter = Offset(slingshotAnchorPx.x + half, slingshotAnchorPx.y + half)
                val pulledCenter = anchorCenter + slingshotPullDelta
                val meterColor = when {
                    charge.powerPercent >= 75 -> QazCoral
                    charge.powerPercent >= 40 -> QazAmber
                    else -> QazCyan
                }
                // Slingshot band
                drawLine(
                    color = meterColor.copy(alpha = 0.9f),
                    start = anchorCenter,
                    end = pulledCenter,
                    strokeWidth = 4.dp.toPx(),
                    cap = StrokeCap.Round,
                )
                drawCircle(
                    color = meterColor.copy(alpha = 0.5f),
                    radius = 10.dp.toPx(),
                    center = anchorCenter,
                )
                // Forward trajectory preview line
                val aimEnd = Offset(
                    anchorCenter.x - slingshotPullDelta.x * 1.8f,
                    anchorCenter.y - slingshotPullDelta.y * 1.8f,
                )
                drawLine(
                    color = QazEmerald.copy(alpha = 0.78f),
                    start = anchorCenter,
                    end = aimEnd,
                    strokeWidth = 2.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f)),
                )
            }
        }

        // Visual position (follows pullback during slingshot charge)
        val drawX = if (isSlingshotCharging) {
            (slingshotAnchorPx.x + slingshotPullDelta.x).coerceIn(0f, (boundsWidthPx - bubbleSizePx).coerceAtLeast(0f))
        } else {
            physics.xPx
        }
        val drawY = if (isSlingshotCharging) {
            (slingshotAnchorPx.y + slingshotPullDelta.y).coerceIn(0f, (boundsHeightPx - bubbleSizePx).coerceAtLeast(0f))
        } else {
            physics.yPx
        }

        // Mini 00..100 Power Meter floating cleanly above the stretched bubble
        if (isSlingshotCharging) {
            val meterColor = when {
                charge.powerPercent >= 75 -> QazCoral
                charge.powerPercent >= 40 -> QazAmber
                else -> QazCyan
            }
            val meterX = (drawX - 18f).coerceIn(8f, (boundsWidthPx - 140f).coerceAtLeast(8f))
            val meterY = (drawY - with(density) { 42.dp.toPx() }).coerceAtLeast(8f)
            Surface(
                color = QazTerminalBg.copy(alpha = 0.94f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.5.dp, meterColor),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .offset { IntOffset(meterX.roundToInt(), meterY.roundToInt()) }
                    .testTag("qaz_bubble_power_meter"),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = "PWR ${charge.formattedMeter}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                        ),
                        color = meterColor,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Box(
                        modifier = Modifier
                            .width(64.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp)),
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawRect(Color(0xFF1D273B))
                            drawRect(
                                color = meterColor,
                                size = size.copy(width = size.width * (charge.powerPercent / 100f)),
                            )
                        }
                    }
                }
            }
        }

        // Movable & Stretchable QAZ Coin + Lock Badge
        Box(
            modifier = Modifier
                .offset { IntOffset(drawX.roundToInt(), drawY.roundToInt()) },
        ) {
            val orbContext = LocalContext.current
            val orbAppearance by com.example.qaz.modular.QazIconAtlasPackCoordinator.liveAppearanceAndMoodState.collectAsState()
            val orbStyleBitmap = remember(orbAppearance.selectedMascotStyleAssetId) {
                com.example.qaz.modular.QazIconAtlasPackCoordinator.decodeCroppedIconById(
                    context = orbContext,
                    assetId = orbAppearance.selectedMascotStyleAssetId,
                    outputSizePx = 128,
                )
            }
            Surface(
                color = QazTerminalBg.copy(alpha = 0.88f),
                shape = CircleShape,
                border = BorderStroke(
                    width = if (isSlingshotCharging) 2.5.dp else 2.dp,
                    brush = Brush.linearGradient(
                        if (isSlingshotCharging) listOf(QazAmber, QazCoral)
                        else listOf(Color(companionMood.auraColorHex), QazMagenta),
                    ),
                ),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .size(bubbleSizeDp)
                    .graphicsLayer {
                        if (isSlingshotCharging && charge.pullDistancePx >= 4f) {
                            rotationZ = charge.aimAngleDeg
                            scaleX = charge.stretchScaleX
                            scaleY = charge.stretchScaleY
                        }
                    }
                    .clip(CircleShape)
                    .clickable {
                        if (!isDragging && !isSlingshotCharging) {
                            if (physics.isMoving) {
                                physics = physics.copy(vxPxPerSec = 0f, vyPxPerSec = 0f, isMoving = false)
                            }
                            val triggered = fourTapDetector.recordTap(System.currentTimeMillis())
                            if (triggered) {
                                currentOnFourTapHiddenGems()
                            } else {
                                onOpenCompanion()
                            }
                        }
                    }
                    .pointerInput(currentLocked, currentBoundsW, currentBoundsH) {
                        val touchSlop = viewConfiguration.touchSlop
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            if (physics.isMoving) {
                                physics = physics.copy(vxPxPerSec = 0f, vyPxPerSec = 0f, isMoving = false)
                            }
                            if (currentLocked) return@awaitEachGesture

                            val downUptimeMs = down.uptimeMillis
                            val startX = physics.xPx
                            val startY = physics.yPx
                            var totalDrag = Offset.Zero
                            var modeDecided = false
                            var longHoldSlingshot = false
                            var dragMoving = false
                            val velocityTracker = VelocityTracker()
                            velocityTracker.addPosition(down.uptimeMillis, down.position)

                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == down.id } ?: event.changes.firstOrNull() ?: break
                                if (!change.pressed) {
                                    // Pointer released
                                    if (longHoldSlingshot) {
                                        fourTapDetector.reset()
                                        val releaseCharge = QazBubblePhysicsEngine.calculateSlingshotCharge(
                                            pullDxPx = slingshotPullDelta.x,
                                            pullDyPx = slingshotPullDelta.y,
                                            maxPullPx = maxPullPx,
                                        )
                                        isSlingshotCharging = false
                                        slingshotPullDelta = Offset.Zero
                                        if (releaseCharge.powerPercent > 0) {
                                            lastLaunchPower = releaseCharge.powerPercent
                                            currentOnBounce(releaseCharge.powerPercent)
                                            physics = BubblePhysicsState(
                                                xPx = startX,
                                                yPx = startY,
                                                vxPxPerSec = releaseCharge.launchVxPxPerSec,
                                                vyPxPerSec = releaseCharge.launchVyPxPerSec,
                                                wallBounces = physics.wallBounces,
                                                isMoving = true,
                                            )
                                        }
                                    } else if (dragMoving) {
                                        fourTapDetector.reset()
                                        isDragging = false
                                        val vel = velocityTracker.calculateVelocity()
                                        val speed = hypot(vel.x.toDouble(), vel.y.toDouble()).toFloat()
                                        if (speed > 260f) {
                                            lastLaunchPower = ((speed / 2400f) * 100f).roundToInt().coerceIn(10, 100)
                                            physics = physics.copy(
                                                vxPxPerSec = vel.x.coerceIn(-2400f, 2400f),
                                                vyPxPerSec = vel.y.coerceIn(-2400f, 2400f),
                                                isMoving = true,
                                            )
                                        } else {
                                            val (fx, fy) = QazBubblePhysicsEngine.positionPxToFraction(
                                                xPx = physics.xPx,
                                                yPx = physics.yPx,
                                                boundsWidthPx = currentBoundsW,
                                                boundsHeightPx = currentBoundsH,
                                                bubbleSizePx = bubbleSizePx,
                                                edgeMarginPx = edgeMarginPx,
                                            )
                                            currentOnSavePos(fx, fy)
                                        }
                                    }
                                    break
                                }

                                val delta = change.position - change.previousPosition
                                totalDrag += delta
                                velocityTracker.addPosition(change.uptimeMillis, change.position)

                                if (!modeDecided) {
                                    val movedDist = hypot(totalDrag.x.toDouble(), totalDrag.y.toDouble()).toFloat()
                                    val heldMs = change.uptimeMillis - downUptimeMs
                                    if (heldMs >= 240L) {
                                        modeDecided = true
                                        longHoldSlingshot = true
                                        isSlingshotCharging = true
                                        slingshotAnchorPx = Offset(startX, startY)
                                        slingshotPullDelta = if (movedDist > maxPullPx && movedDist > 0f) {
                                            Offset(totalDrag.x * (maxPullPx / movedDist), totalDrag.y * (maxPullPx / movedDist))
                                        } else totalDrag
                                        physics = physics.copy(isMoving = false, vxPxPerSec = 0f, vyPxPerSec = 0f)
                                        change.consume()
                                    } else if (movedDist > touchSlop) {
                                        modeDecided = true
                                        dragMoving = true
                                        isDragging = true
                                        physics = physics.copy(isMoving = false, vxPxPerSec = 0f, vyPxPerSec = 0f)
                                        change.consume()
                                    }
                                } else {
                                    change.consume()
                                    if (longHoldSlingshot) {
                                        val nextPull = slingshotPullDelta + delta
                                        val d = hypot(nextPull.x.toDouble(), nextPull.y.toDouble()).toFloat()
                                        slingshotPullDelta = if (d > maxPullPx) {
                                            Offset(nextPull.x * (maxPullPx / d), nextPull.y * (maxPullPx / d))
                                        } else nextPull
                                    } else if (dragMoving) {
                                        val minX = edgeMarginPx
                                        val minY = edgeMarginPx
                                        val maxX = (currentBoundsW - bubbleSizePx - edgeMarginPx).coerceAtLeast(minX)
                                        val maxY = (currentBoundsH - bubbleSizePx - edgeMarginPx).coerceAtLeast(minY)
                                        physics = physics.copy(
                                            xPx = (physics.xPx + delta.x).coerceIn(minX, maxX),
                                            yPx = (physics.yPx + delta.y).coerceIn(minY, maxY),
                                        )
                                    }
                                }
                            }
                        }
                    }
                    .testTag("qaz_companion_fab"),
            ) {
                val orbDesc = if (locked) {
                    "Open QAZ Companion (${orbAppearance.selectedMascotStyleName}, Locked)"
                } else {
                    "Open QAZ Companion (${orbAppearance.selectedMascotStyleName}, Drag or Hold & Pull to Shoot)"
                }
                if (orbStyleBitmap != null) {
                    Image(
                        bitmap = orbStyleBitmap.asImageBitmap(),
                        contentDescription = orbDesc,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(2.dp)
                            .graphicsLayer {
                                if (isSlingshotCharging && charge.pullDistancePx >= 4f) {
                                    rotationZ = -charge.aimAngleDeg
                                }
                            }
                            .clip(CircleShape),
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.qaz_companion_avatar),
                        contentDescription = orbDesc,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(3.dp)
                            .graphicsLayer {
                                if (isSlingshotCharging && charge.pullDistancePx >= 4f) {
                                    rotationZ = -charge.aimAngleDeg
                                }
                            }
                            .clip(CircleShape),
                    )
                }
            }

            // Lock / Unlock Pin Pill (48dp touch area wrapping compact 24dp badge)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset(x = (-16).dp, y = 10.dp)
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onToggleLock)
                    .testTag("qaz_bubble_lock_toggle"),
            ) {
                Surface(
                    color = if (locked) QazAmber.copy(alpha = 0.94f) else QazSurface.copy(alpha = 0.94f),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, if (locked) QazAmber else QazCyan.copy(alpha = 0.85f)),
                    modifier = Modifier.size(24.dp),
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Icon(
                            imageVector = if (locked) Icons.Default.Lock else Icons.Default.LockOpen,
                            contentDescription = if (locked) "Unlock QAZ bubble" else "Lock QAZ bubble",
                            tint = if (locked) Color(0xFF0A0F1A) else QazCyan,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
            }

            // Graphical Phase 9C Mood Jewel Pip (top-right edge; no ASCII text or HP/SP clutter outside arcade)
            Surface(
                color = QazTerminalBg.copy(alpha = 0.94f),
                shape = CircleShape,
                border = BorderStroke(1.5.dp, Color(companionMood.auraColorHex)),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 4.dp, y = (-4).dp)
                    .size(16.dp)
                    .testTag("qaz_bubble_mood_pip"),
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Canvas(modifier = Modifier.size(8.dp)) {
                        drawCircle(color = Color(companionMood.auraColorHex))
                    }
                }
            }
        }
    }
}
