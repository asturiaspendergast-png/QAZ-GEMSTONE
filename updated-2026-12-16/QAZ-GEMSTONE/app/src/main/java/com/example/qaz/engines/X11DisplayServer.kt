package com.example.qaz.engines

import com.example.qaz.model.X11AppKind
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.InetAddress
import java.net.ServerSocket
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

data class X11ServerState(
    val displayId: String = ":0",
    val port: Int = 6000,
    val serverRunning: Boolean = false,
    val activeWindows: List<X11AppKind> = listOf(X11AppKind.XCLOCK),
    val focusedWindow: X11AppKind = X11AppKind.XCLOCK,
    val x11Log: List<String> = listOf("QAZ X11 Framebuffer Host ready on DISPLAY=:0"),
)

/**
 * QAZ-owned local X11 forwarding server and windowed framebuffer host.
 * Listens on loopback 127.0.0.1:6000 (or ephemeral fallback if busy) for local X11
 * client connections / QAZ X11 draw messages and manages active X11 desktop windows.
 */
class X11DisplayServer {
    private val _state = MutableStateFlow(X11ServerState())
    val state: StateFlow<X11ServerState> = _state.asStateFlow()

    private val running = AtomicBoolean(false)
    private val socketLock = Any()
    private var serverSocket: ServerSocket? = null
    private val executor = Executors.newSingleThreadExecutor { r ->
        Thread(r, "qaz-x11-display").apply { isDaemon = true }
    }

    fun startLoopbackServer() {
        if (!running.compareAndSet(false, true)) return
        runCatching {
            executor.execute {
                try {
                    val socket = runCatching {
                        ServerSocket(6000, 8, InetAddress.getByName("127.0.0.1"))
                    }.getOrElse {
                        ServerSocket(0, 8, InetAddress.getByName("127.0.0.1"))
                    }
                    synchronized(socketLock) {
                        if (!running.get()) {
                            runCatching { socket.close() }
                            return@execute
                        }
                        serverSocket = socket
                    }
                    val boundPort = socket.localPort
                    appendLog("X11 loopback socket listening on 127.0.0.1:$boundPort (DISPLAY=:0)")
                    _state.value = _state.value.copy(serverRunning = true, port = boundPort)

                    while (running.get() && !socket.isClosed) {
                        val client = runCatching { socket.accept() }.getOrNull() ?: break
                        val remote = client.remoteSocketAddress?.toString() ?: "local"
                        appendLog("X11 client connected: $remote")
                        runCatching {
                            val reader = BufferedReader(InputStreamReader(client.getInputStream()))
                            val line = reader.readLine()
                            if (!line.isNullOrBlank()) {
                                appendLog("X11 event: ${line.take(64)}")
                            }
                            client.close()
                        }
                    }
                } catch (ex: Exception) {
                    appendLog("X11 server notice: ${ex.message ?: "loopback stopped"}")
                } finally {
                    synchronized(socketLock) {
                        runCatching { serverSocket?.close() }
                        serverSocket = null
                    }
                    _state.value = _state.value.copy(serverRunning = false)
                    running.set(false)
                }
            }
        }.onFailure {
            running.set(false)
        }
    }

    fun stopLoopbackServer() {
        running.set(false)
        synchronized(socketLock) {
            runCatching { serverSocket?.close() }
            serverSocket = null
        }
        _state.value = _state.value.copy(serverRunning = false)
        appendLog("X11 loopback socket stopped.")
    }

    fun launchWindow(app: X11AppKind) {
        val current = _state.value.activeWindows
        val next = if (app in current) current else current + app
        _state.value = _state.value.copy(activeWindows = next, focusedWindow = app)
        appendLog("X11 window mapped: ${app.command} on DISPLAY=${_state.value.displayId}")
    }

    fun focusWindow(app: X11AppKind) {
        _state.value = _state.value.copy(focusedWindow = app)
    }

    fun closeWindow(app: X11AppKind) {
        val remaining = _state.value.activeWindows.filterNot { it == app }
        _state.value = _state.value.copy(
            activeWindows = remaining,
            focusedWindow = remaining.lastOrNull() ?: X11AppKind.XCLOCK,
        )
        appendLog("X11 window unmapped: ${app.command}")
    }

    private fun appendLog(msg: String) {
        _state.value = _state.value.copy(x11Log = (_state.value.x11Log + msg).takeLast(24))
    }

    fun shutdown() {
        stopLoopbackServer()
        executor.shutdownNow()
    }
}
