package app.prism.data.auth

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStream
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

data class OAuthCallbackResult(
    val code: String?,
    val state: String?,
    val error: String?,
    val rawParams: Map<String, String>,
)

/**
 * Tiny loopback HTTP server bound to 127.0.0.1 that catches OAuth redirects from
 * Chrome Custom Tabs on the same Android device. Pure JVM sockets — zero dependencies.
 *
 * Handles browser preconnects, favicon probes, and unrelated paths gracefully without
 * resolving early. Only a request to [expectedPath] with a `code` or `error` completes.
 */
class LoopbackCallbackServer(
    preferredPort: Int,
    private val redirectHost: String = "127.0.0.1",
    val expectedPath: String,
    private val expectedState: String? = null,
) : AutoCloseable {
    private val serverSocket: ServerSocket
    val port: Int
    val boundRedirectUri: String

    private val closed = AtomicBoolean(false)
    private val resultChannel = Channel<OAuthCallbackResult>(capacity = 1)

    init {
        val socket = ServerSocket()
        socket.reuseAddress = true
        try {
            socket.bind(InetSocketAddress(InetAddress.getByName("127.0.0.1"), preferredPort), 32)
        } catch (e: Exception) {
            socket.close()
            if (preferredPort != 0) {
                throw IllegalStateException(
                    "Local port $preferredPort is in use. Close any unfinished sign-in in another app and retry, or use paste-code sign-in.",
                    e,
                )
            } else throw e
        }
        serverSocket = socket
        port = socket.localPort
        boundRedirectUri = "http://$redirectHost:$port$expectedPath"
    }

    /** Starts accepting connections in background. Safe to call once. */
    fun startListening(scope: CoroutineScope) {
        scope.launch(Dispatchers.IO) {
            while (!closed.get() && isActive) {
                val socket = try {
                    serverSocket.accept()
                } catch (_: Exception) {
                    if (closed.get()) break else continue
                }
                launch(Dispatchers.IO) {
                    try {
                        handleSocket(socket)
                    } catch (_: Exception) {
                        try { socket.close() } catch (_: Exception) {}
                    }
                }
            }
        }
    }

    suspend fun awaitCallback(timeoutMs: Long = 5 * 60 * 1000): OAuthCallbackResult =
        withTimeout(timeoutMs) { resultChannel.receive() }

    private fun handleSocket(socket: Socket) {
        socket.soTimeout = 4000
        socket.getInputStream().use { input ->
            val reader = BufferedReader(InputStreamReader(input, Charsets.UTF_8))
            val requestLine = reader.readLine()
            if (requestLine == null) {
                socket.close()
                return
            }
            val parts = requestLine.split(" ")
            val rawTarget = if (parts.size >= 2) parts[1] else "/"
            var line = reader.readLine()
            while (!line.isNullOrEmpty()) {
                line = reader.readLine()
            }
            val pathPart = rawTarget.substringBefore("?")
            val queryPart = rawTarget.substringAfter("?", "")
            val out = socket.getOutputStream()

            if (pathPart != expectedPath) {
                writeHttp(out, 204, "text/plain", "")
                socket.close()
                return
            }

            val params = Pkce.parseQuery(queryPart)
            val err = params["error"]
            val code = params["code"]
            val state = params["state"]
            if (expectedState != null && state != expectedState) {
                writeHttp(out, 400, "text/html; charset=utf-8", simpleHtml("State mismatch", "This callback did not match the pending sign-in. Return to Prism and try signing in again."))
                socket.close()
                return
            }
            if (code.isNullOrBlank() && err == null) {
                writeHttp(out, 400, "text/html; charset=utf-8", simpleHtml("Missing code", "The redirect did not include an authorization code. Return to Prism and try again."))
                socket.close()
                return
            }
            if (err != null) {
                writeHttp(out, 200, "text/html; charset=utf-8", simpleHtml("Sign-in wasn't completed", "You can close this tab and return to Prism."))
                resultChannel.trySend(OAuthCallbackResult(null, state, err, params))
            } else {
                writeHttp(out, 200, "text/html; charset=utf-8", simpleHtml("Connected to Prism", "You're signed in. Close this tab and return to Prism — your first question is waiting."))
                resultChannel.trySend(OAuthCallbackResult(code, state, null, params))
            }
            socket.close()
        }
    }

    private fun writeHttp(out: OutputStream, status: Int, contentType: String, body: String) {
        val bytes = body.toByteArray(Charsets.UTF_8)
        val statusText = when (status) {
            200 -> "OK"
            204 -> "No Content"
            400 -> "Bad Request"
            else -> "OK"
        }
        val headers = buildString {
            append("HTTP/1.1 $status $statusText\r\n")
            append("Content-Type: $contentType\r\n")
            append("Content-Length: ${bytes.size}\r\n")
            append("Cache-Control: no-store\r\n")
            append("Connection: close\r\n\r\n")
        }
        out.write(headers.toByteArray(Charsets.UTF_8))
        out.write(bytes)
        out.flush()
    }

    private fun simpleHtml(title: String, message: String): String = """
        <!doctype html>
        <html><head><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Prism</title>
        <style>
        body { margin: 0; font-family: system-ui, sans-serif; background: #f7f2fa; color: #1d1b20; display: flex; align-items: center; justify-content: center; min-height: 100vh; }
        main { max-width: 380px; padding: 32px; margin: 16px; background: #ffffff; border-radius: 24px; }
        h1 { font-size: 22px; font-weight: 600; margin: 0 0 12px; }
        p { font-size: 15px; line-height: 1.5; color: #49454f; margin: 0; }
        </style></head>
        <body><main><h1>$title</h1><p>$message</p></main></body></html>
    """.trimIndent()

    override fun close() {
        if (closed.compareAndSet(false, true)) {
            try { serverSocket.close() } catch (_: Exception) {}
            resultChannel.close()
        }
    }
}
