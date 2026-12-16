package com.example.qaz.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.qaz.engines.X11ServerState
import com.example.qaz.model.X11AppKind
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.QazAmber
import com.example.ui.theme.QazBorder
import com.example.ui.theme.QazCyan
import com.example.ui.theme.QazEmerald
import com.example.ui.theme.QazMagenta
import com.example.ui.theme.QazSurface
import com.example.ui.theme.QazTerminalBg
import com.example.ui.theme.QazViolet
import kotlinx.coroutines.delay
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun X11DisplayScreen(
    x11State: X11ServerState,
    ptyCount: Int,
    mountCount: Int,
    onToggleServer: () -> Unit,
    onLaunchWindow: (X11AppKind) -> Unit,
    onFocusWindow: (X11AppKind) -> Unit,
    onCloseWindow: (X11AppKind) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // X11 Display Server Bar
        Surface(
            color = QazSurface,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, QazBorder),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "X11 Forwarding Host · DISPLAY=${x11State.displayId}",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (x11State.serverRunning) QazMagenta else MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = if (x11State.serverRunning) {
                            "Loopback active on 127.0.0.1:${x11State.port}"
                        } else {
                            "Loopback socket stopped"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Button(
                    onClick = onToggleServer,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("x11_toggle_server_btn"),
                ) {
                    Icon(
                        imageVector = if (x11State.serverRunning) Icons.Default.Stop else Icons.Default.PlayArrow,
                        contentDescription = if (x11State.serverRunning) "Stop X11 Server" else "Start X11 Server",
                    )
                    Text(if (x11State.serverRunning) "Stop" else "Start")
                }
            }
        }

        // Launch X11 Apps Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            X11AppKind.entries.forEach { app ->
                val isOpen = app in x11State.activeWindows
                val isFocused = isOpen && x11State.focusedWindow == app
                Surface(
                    color = if (isFocused) QazMagenta.copy(alpha = 0.2f) else QazSurface,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, if (isFocused) QazMagenta else QazBorder),
                    modifier = Modifier
                        .sizeIn(minHeight = 48.dp)
                        .clickable {
                            if (isOpen) onFocusWindow(app) else onLaunchWindow(app)
                        }
                        .testTag("x11_app_chip_${app.command}"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = if (isOpen) app.command else "+ ${app.command}",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isFocused) QazMagenta else MaterialTheme.colorScheme.onSurface,
                        )
                        if (isOpen) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close ${app.command}",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .size(16.dp)
                                    .clickable { onCloseWindow(app) },
                            )
                        }
                    }
                }
            }
        }

        // Focused X11 Framebuffer Window
        Surface(
            color = QazTerminalBg,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, QazMagenta.copy(alpha = 0.55f)),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) {
            val active = x11State.activeWindows
            if (active.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "No X11 windows mapped. Tap xclock, xsysmon, xcalc, or xdraw above.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                val win = if (x11State.focusedWindow in active) x11State.focusedWindow else active.last()
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(QazSurface)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = win.windowTitle,
                            style = MaterialTheme.typography.labelMedium,
                            color = QazMagenta,
                        )
                        IconButton(
                            onClick = { onCloseWindow(win) },
                            modifier = Modifier.size(48.dp),
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Close window", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(10.dp),
                    ) {
                        when (win) {
                            X11AppKind.XCLOCK -> XClockCanvasWindow()
                            X11AppKind.XSYSMON -> XSysMonCanvasWindow(x11State, ptyCount, mountCount)
                            X11AppKind.XCALC -> XCalcWindow()
                            X11AppKind.XDRAW -> XDrawCanvasWindow()
                        }
                    }
                }
            }
        }

        // X11 Event Log
        Surface(
            color = QazSurface,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, QazBorder),
            modifier = Modifier
                .fillMaxWidth()
                .height(86.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(8.dp),
            ) {
                x11State.x11Log.forEach { entry ->
                    Text(
                        text = entry,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun XClockCanvasWindow() {
    var tick by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            tick++
            delay(1000L)
        }
    }
    val cal = remember(tick) { Calendar.getInstance() }
    val sec = cal.get(Calendar.SECOND)
    val min = cal.get(Calendar.MINUTE)
    val hr = cal.get(Calendar.HOUR)
    val digital = "%02d:%02d:%02d".format(cal.get(Calendar.HOUR_OF_DAY), min, sec)

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Canvas(
            modifier = Modifier
                .size(200.dp)
                .testTag("xclock_canvas"),
        ) {
            val radius = size.minDimension * 0.44f
            val center = Offset(size.width / 2f, size.height / 2f)
            drawCircle(color = QazCyan.copy(alpha = 0.25f), radius = radius, center = center, style = Stroke(4f))
            for (i in 0 until 12) {
                val angle = (i * 30.0 - 90.0) * PI / 180.0
                val p1 = Offset(center.x + (radius * 0.84f * cos(angle)).toFloat(), center.y + (radius * 0.84f * sin(angle)).toFloat())
                val p2 = Offset(center.x + (radius * 0.96f * cos(angle)).toFloat(), center.y + (radius * 0.96f * sin(angle)).toFloat())
                drawLine(QazCyan, p1, p2, strokeWidth = 4f, cap = StrokeCap.Round)
            }
            val hrAngle = (((hr + min / 60.0) * 30.0) - 90.0) * PI / 180.0
            val minAngle = (((min + sec / 60.0) * 6.0) - 90.0) * PI / 180.0
            val secAngle = ((sec * 6.0) - 90.0) * PI / 180.0

            drawLine(
                color = QazViolet,
                start = center,
                end = Offset(center.x + (radius * 0.52f * cos(hrAngle)).toFloat(), center.y + (radius * 0.52f * sin(hrAngle)).toFloat()),
                strokeWidth = 8f,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = QazCyan,
                start = center,
                end = Offset(center.x + (radius * 0.74f * cos(minAngle)).toFloat(), center.y + (radius * 0.74f * sin(minAngle)).toFloat()),
                strokeWidth = 5f,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = QazMagenta,
                start = center,
                end = Offset(center.x + (radius * 0.85f * cos(secAngle)).toFloat(), center.y + (radius * 0.85f * sin(secAngle)).toFloat()),
                strokeWidth = 2.5f,
                cap = StrokeCap.Round,
            )
            drawCircle(color = QazEmerald, radius = 6f, center = center)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = digital,
            style = MaterialTheme.typography.headlineSmall.copy(fontFamily = JetBrainsMonoFontFamily),
            color = QazCyan,
        )
    }
}

@Composable
private fun XSysMonCanvasWindow(
    x11State: X11ServerState,
    ptyCount: Int,
    mountCount: Int,
) {
    val runtime = Runtime.getRuntime()
    val usedMb = ((runtime.totalMemory() - runtime.freeMemory()) / (1024 * 1024)).toInt()
    val maxMb = (runtime.maxMemory() / (1024 * 1024)).toInt().coerceAtLeast(1)
    val heapRatio = (usedMb.toFloat() / maxMb.toFloat()).coerceIn(0.05f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("KERNEL & SANDBOX TELEMETRY (DISPLAY=:0)", style = MaterialTheme.typography.labelMedium, color = QazEmerald)
        TelemetryBar("JVM Heap Memory", "$usedMb MB / $maxMb MB", heapRatio, QazCyan)
        TelemetryBar("Active PTY Sessions", "$ptyCount / 4", (ptyCount / 4f).coerceIn(0.1f, 1f), QazViolet)
        TelemetryBar("X11 Mapped Windows", "${x11State.activeWindows.size} / 4", (x11State.activeWindows.size / 4f).coerceIn(0.1f, 1f), QazMagenta)
        TelemetryBar("Mounted SAF Volumes", "$mountCount active", (mountCount / 4f).coerceIn(0.08f, 1f), QazEmerald)
    }
}

@Composable
private fun TelemetryBar(label: String, valueText: String, fraction: Float, barColor: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
            Text(valueText, style = MaterialTheme.typography.labelSmall, color = barColor)
        }
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp),
        ) {
            drawRoundRect(color = QazBorder.copy(alpha = 0.4f), size = size)
            drawRoundRect(
                color = barColor,
                size = androidx.compose.ui.geometry.Size(size.width * fraction, size.height),
            )
        }
    }
}

@Composable
private fun XCalcWindow() {
    var display by rememberSaveable { mutableStateOf("0") }
    var pendingOp by rememberSaveable { mutableStateOf<String?>(null) }
    var acc by rememberSaveable { mutableStateOf(0.0) }
    var resetNext by rememberSaveable { mutableStateOf(false) }

    fun pressDigit(d: String) {
        display = if (resetNext || display == "0") {
            resetNext = false
            if (d == ".") "0." else d
        } else {
            if (d == "." && display.contains(".")) display else display + d
        }
    }

    fun applyOp(nextOp: String?) {
        val current = display.toDoubleOrNull() ?: 0.0
        val result = when (pendingOp) {
            "+" -> acc + current
            "-" -> acc - current
            "*" -> acc * current
            "/" -> if (current == 0.0) 0.0 else acc / current
            else -> current
        }
        acc = result
        display = if (result % 1.0 == 0.0) result.toLong().toString() else "%.4f".format(result).trimEnd('0').trimEnd('.')
        pendingOp = nextOp
        resetNext = true
    }

    val rows = listOf(
        listOf("7", "8", "9", "/"),
        listOf("4", "5", "6", "*"),
        listOf("1", "2", "3", "-"),
        listOf("C", "0", "=", "+"),
    )

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Surface(
            color = QazSurface,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, QazCyan),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = display,
                style = MaterialTheme.typography.headlineSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                color = QazCyan,
                modifier = Modifier
                    .padding(12.dp)
                    .testTag("xcalc_display"),
            )
        }

        rows.forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                row.forEach { key ->
                    OutlinedButton(
                        onClick = {
                            when (key) {
                                "C" -> {
                                    display = "0"
                                    acc = 0.0
                                    pendingOp = null
                                }
                                "+", "-", "*", "/" -> applyOp(key)
                                "=" -> applyOp(null)
                                else -> pressDigit(key)
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize(),
                    ) {
                        Text(key, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

private data class DrawStroke(val color: Color, val points: List<Offset>)

@Composable
private fun XDrawCanvasWindow() {
    val strokes = remember { mutableStateListOf<DrawStroke>() }
    var activeColor by remember { mutableStateOf(QazCyan) }
    val palette = listOf(QazCyan, QazMagenta, QazEmerald, QazAmber, Color.White)

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                palette.forEach { swatch ->
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(swatch)
                            .clickable { activeColor = swatch },
                    )
                }
            }
            OutlinedButton(onClick = { strokes.clear() }, modifier = Modifier.sizeIn(minHeight = 44.dp)) {
                Text("Clear Canvas")
            }
        }

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .background(QazTerminalBg, RoundedCornerShape(12.dp))
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { start ->
                            strokes.add(DrawStroke(activeColor, listOf(start)))
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            val lastIdx = strokes.lastIndex
                            if (lastIdx >= 0) {
                                val last = strokes[lastIdx]
                                strokes[lastIdx] = last.copy(points = last.points + change.position)
                            }
                        },
                    )
                }
                .testTag("xdraw_canvas"),
        ) {
            strokes.forEach { stroke ->
                if (stroke.points.size >= 2) {
                    val path = Path().apply {
                        moveTo(stroke.points.first().x, stroke.points.first().y)
                        stroke.points.drop(1).forEach { lineTo(it.x, it.y) }
                    }
                    drawPath(path = path, color = stroke.color, style = Stroke(width = 6f, cap = StrokeCap.Round))
                }
            }
        }
    }
}
