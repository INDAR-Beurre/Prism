package app.prism.ui.web

import android.annotation.SuppressLint
import android.app.ActivityManager
import android.content.Context
import android.graphics.Color
import android.os.Message
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.webkit.WebSettingsCompat
import androidx.webkit.WebViewFeature
import app.prism.core.model.LaneStatus
import app.prism.core.model.ProviderId
import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

/** A prompt Prism wants driven through the embedded provider web apps. */
data class WebRelayRequest(
    val id: String,
    val prompt: String,
    val providers: List<ProviderId>,
)

/** Progress of one provider's web app while answering a relayed prompt. */
data class WebRelayUpdate(
    val id: String,
    val provider: ProviderId,
    val status: LaneStatus,
    val text: String = "",
    val error: String? = null,
)

/** Cancels relay work for a whole turn, or for one provider in that turn. */
data class WebRelayCancel(
    val id: String,
    val provider: ProviderId? = null,
)

/**
 * Process-wide bridge between Prism's Compare state and the hidden web-app relay host.
 * Prism asks the relay to send a prompt into each provider's real web UI; the relay reports
 * streaming/finished text back so lanes fill in live.
 */
object WebRelayBus {
    private val _requests = MutableSharedFlow<WebRelayRequest>(extraBufferCapacity = 8)
    val requests: SharedFlow<WebRelayRequest> = _requests.asSharedFlow()

    private val _updates = MutableSharedFlow<WebRelayUpdate>(extraBufferCapacity = 256)
    val updates: SharedFlow<WebRelayUpdate> = _updates.asSharedFlow()

    private val _cancels = MutableSharedFlow<WebRelayCancel>(extraBufferCapacity = 8)
    val cancels: SharedFlow<WebRelayCancel> = _cancels.asSharedFlow()

    private val _resets = MutableSharedFlow<Unit>(extraBufferCapacity = 2)
    val resets: SharedFlow<Unit> = _resets.asSharedFlow()

    fun submit(request: WebRelayRequest) { _requests.tryEmit(request) }
    fun update(update: WebRelayUpdate) { _updates.tryEmit(update) }
    fun cancel(id: String, provider: ProviderId? = null) { _cancels.tryEmit(WebRelayCancel(id, provider)) }
    fun resetAll() { _resets.tryEmit(Unit) }
}

/** Hidden full-size host for relay WebViews, mounted behind Prism's opaque UI in MainActivity. */
@Composable
fun WebRelayHost(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var container by remember { mutableStateOf<FrameLayout?>(null) }
    val workers = remember { mutableMapOf<ProviderId, RelayWebView>() }
    val jobs = remember { mutableMapOf<Pair<String, ProviderId>, Job>() }
    val lowMemory = remember {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        am != null && (am.isLowRamDevice || am.memoryClass < 512)
    }
    val gate = remember { Semaphore(if (lowMemory) 2 else ProviderId.entries.size) }

    fun destroyWorkers() {
        workers.values.forEach { wv ->
            runCatching {
                wv.onRendererGone = null
                wv.stopLoading()
                (wv.parent as? ViewGroup)?.removeView(wv)
                wv.destroy()
            }
        }
        workers.clear()
    }

    DisposableEffect(Unit) {
        onDispose {
            // Interrupt any in-flight lanes so Compare doesn't stay stuck on "Connecting".
            jobs.keys.toList().forEach { key ->
                WebRelayBus.update(
                    WebRelayUpdate(key.first, key.second, LaneStatus.ERROR, error = "Web relay interrupted. Tap Retry."),
                )
            }
            jobs.values.forEach { it.cancel() }
            jobs.clear()
            destroyWorkers()
        }
    }

    LaunchedEffect(container) {
        val host = container ?: return@LaunchedEffect
        WebRelayBus.requests.collect { request ->
            request.providers.forEach { provider ->
                val key = request.id to provider
                jobs.remove(key)?.cancel()
                val job = scope.launch {
                    try {
                        gate.withPermit {
                            runRelayProvider(host, workers, provider, request)
                        }
                    } finally {
                        jobs.remove(key)
                        if (jobs.keys.none { it.first == request.id }) {
                            // Free WebView renderers between turns on low-RAM devices (and drop
                            // failed/login pages everywhere) so memory never piles up.
                            if (lowMemory) destroyWorkers()
                        }
                    }
                }
                jobs[key] = job
            }
        }
    }

    LaunchedEffect(container) {
        WebRelayBus.cancels.collect { cancel ->
            if (cancel.provider == null) {
                jobs.keys.filter { it.first == cancel.id }.forEach { key -> jobs.remove(key)?.cancel() }
            } else {
                jobs.remove(cancel.id to cancel.provider)?.cancel()
            }
        }
    }

    LaunchedEffect(container) {
        WebRelayBus.resets.collect {
            // A new Prism chat should start fresh web conversations on the next prompt.
            workers.forEach { (provider, wv) ->
                runCatching {
                    wv.stopLoading()
                    wv.loadUrl(WebTargets.homeUrl(provider))
                }
            }
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            FrameLayout(ctx).apply {
                visibility = View.VISIBLE
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
                isFocusable = false
                isClickable = false
                container = this
            }
        },
    )
}

/** WebView that never consumes touches, so it can sit behind Prism's UI safely. */
private class RelayWebView(context: Context) : WebView(context) {
    var onRendererGone: (() -> Unit)? = null
    override fun onTouchEvent(event: MotionEvent?): Boolean = false
    override fun dispatchTouchEvent(event: MotionEvent?): Boolean = false
}

@SuppressLint("SetJavaScriptEnabled")
private fun createRelayWebView(host: FrameLayout, provider: ProviderId): RelayWebView {
    val wv = RelayWebView(host.context)
    wv.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
    wv.isFocusable = false
    wv.isFocusableInTouchMode = false
    wv.setBackgroundColor(Color.WHITE)
    wv.settings.apply {
        javaScriptEnabled = true
        domStorageEnabled = true
        databaseEnabled = true
        javaScriptCanOpenWindowsAutomatically = false
        setSupportMultipleWindows(false)
        mediaPlaybackRequiresUserGesture = false
        loadsImagesAutomatically = false
        blockNetworkImage = true
        userAgentString = WebTargets.userAgent(desktop = false)
        useWideViewPort = true
        loadWithOverviewMode = true
        mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
        safeBrowsingEnabled = true
        cacheMode = WebSettings.LOAD_DEFAULT
        if (WebViewFeature.isFeatureSupported(WebViewFeature.ALGORITHMIC_DARKENING)) {
            WebSettingsCompat.setAlgorithmicDarkeningAllowed(this, true)
        }
    }
    CookieManager.getInstance().apply {
        setAcceptCookie(true)
        setAcceptThirdPartyCookies(wv, true)
    }
    wv.webViewClient = object : WebViewClient() {
        override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
            val scheme = request.url.scheme?.lowercase() ?: return true
            return scheme != "http" && scheme != "https"
        }

        override fun onRenderProcessGone(view: WebView, detail: RenderProcessGoneDetail): Boolean {
            (view as? RelayWebView)?.onRendererGone?.invoke()
            runCatching {
                (view.parent as? ViewGroup)?.removeView(view)
                view.destroy()
            }
            return true
        }
    }
    wv.webChromeClient = object : WebChromeClient() {
        override fun onCreateWindow(view: WebView?, isDialog: Boolean, isUserGesture: Boolean, resultMsg: Message?): Boolean = false
    }
    host.addView(
        wv,
        FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT,
        ),
    )
    return wv
}

private suspend fun evalRaw(wv: WebView, script: String): String {
    val raw = withContext(Dispatchers.Main.immediate) {
        withTimeoutOrNull(1500L) {
            suspendCancellableCoroutine<String?> { cont ->
                try {
                    wv.evaluateJavascript(script) { value -> if (cont.isActive) cont.resume(value) }
                } catch (e: Exception) {
                    if (cont.isActive) cont.resume(null)
                }
            }
        }
    }
    return raw.orEmpty()
}

private fun decodeJsString(raw: String): String {
    if (raw.isBlank() || raw == "null" || raw == "\"\"") return ""
    return runCatching { Gson().fromJson(raw, String::class.java) }.getOrNull()?.trim().orEmpty()
}

private fun isAuthUrl(provider: ProviderId, url: String?): Boolean {
    if (url.isNullOrBlank()) return false
    if (!WebTargets.isProviderHost(provider, url)) return true
    val lower = url.lowercase()
    return lower.contains("/login") || lower.contains("/signin") || lower.contains("/sign_in") || lower.contains("/auth")
}

/**
 * Drives one provider's real web app: wait for its composer, insert the prompt, submit it,
 * then poll the newest assistant reply until it stops changing. Emits lane updates as it goes.
 */
private suspend fun runRelayProvider(
    host: FrameLayout,
    workers: MutableMap<ProviderId, RelayWebView>,
    provider: ProviderId,
    request: WebRelayRequest,
) {
    fun emit(status: LaneStatus, text: String = "", error: String? = null) {
        WebRelayBus.update(WebRelayUpdate(request.id, provider, status, text, error))
    }

    emit(LaneStatus.CONNECTING)
    val wv = withContext(Dispatchers.Main.immediate) {
        workers.getOrPut(provider) { createRelayWebView(host, provider) }
    }
    fun fail(message: String) {
        if (workers[provider] === wv) workers.remove(provider)
        runCatching {
            wv.onRendererGone = null
            (wv.parent as? ViewGroup)?.removeView(wv)
            wv.destroy()
        }
        emit(LaneStatus.ERROR, error = message)
    }
    wv.onRendererGone = {
        if (workers[provider] === wv) workers.remove(provider)
        WebRelayBus.update(
            WebRelayUpdate(request.id, provider, LaneStatus.ERROR, error = "${provider.displayName} web ran out of memory. Close other apps and Retry."),
        )
    }
    try {
        // Start on the provider home if nothing is loaded yet, or if we're stuck on a login page.
        val current = wv.url
        if (current.isNullOrBlank() || !current.startsWith("http") || isAuthUrl(provider, current)) {
            withContext(Dispatchers.Main.immediate) { wv.loadUrl(WebTargets.homeUrl(provider)) }
        }

        // 1) Wait for a usable composer (page hydration, cookie/consent walls, redirects).
        val composerDeadline = System.currentTimeMillis() + 30_000L
        var filled = false
        var offHostTicks = 0
        var readySince = 0L
        while (System.currentTimeMillis() < composerDeadline) {
            currentCoroutineContext().ensureActive()
            val url = wv.url
            if (WebTargets.isProviderHost(provider, url) && !isAuthUrl(provider, url)) {
                offHostTicks = 0
                // Wait until the page is fully loaded AND hydrated before touching the composer;
                // clicking send during hydration can reload the page instead of submitting.
                val ready = evalRaw(wv, WebTargets.readyStateScript()).trim('"')
                if (ready != "complete") {
                    readySince = 0L
                    delay(500L)
                    continue
                }
                val now = System.currentTimeMillis()
                if (readySince == 0L) readySince = now
                val hydrated = evalRaw(wv, WebTargets.hydratedScript(provider)).trim('"') == "true"
                if (!hydrated && now - readySince < 7000L) {
                    delay(400L)
                    continue
                }
                val dismissed = evalRaw(wv, WebTargets.dismissConsentScript()).trim('"')
                if (dismissed.isNotEmpty()) {
                    delay(700L)
                    continue
                }
                val result = evalRaw(wv, WebTargets.prefillScript(provider, request.prompt))
                if (result.trim('"') == "true") {
                    delay(900L)
                    filled = true
                    break
                }
            } else {
                offHostTicks++
                if (offHostTicks >= 10) break
            }
            delay(800L)
        }
        if (!filled) {
            fail(WebTargets.relaySignInHint(provider))
            return
        }

        // 2) Capture the current last reply so we can tell the new answer apart.
        val baselineRaw = evalRaw(wv, WebTargets.replyScript(provider))
        val baseline = decodeJsString(baselineRaw)
        delay(900L)

        // Consent/cookie dialogs sometimes appear right after hydration (Google's "Before you
        // continue", ChatGPT cookie banner); clear them before trying to send.
        val dismissedBefore = evalRaw(wv, WebTargets.dismissConsentScript()).trim('"')
        if (dismissedBefore.isNotEmpty()) {
            delay(800L)
        }

        // 3) Submit the prompt. Clicking can navigate the page and drop the JS callback, so we
        // don't rely on the script's return value; we retry while the composer still holds the
        // prompt (React/Gemini sometimes need a moment before the send button is clickable).
        val subRaw = evalRaw(wv, WebTargets.submitScript(provider))
        val sentAt = System.currentTimeMillis()
        var submitTries = 1
        var lastSubmitAt = sentAt

        // 4) Poll the newest assistant reply; stream partial text and finish when it stabilizes.
        var lastText = ""
        var stable = 0
        val maxWaitMs = 150_000L
        while (System.currentTimeMillis() - sentAt < maxWaitMs) {
            currentCoroutineContext().ensureActive()
            delay(1100L)
            val rawReply = evalRaw(wv, WebTargets.replyScript(provider))
            val text = decodeJsString(rawReply)
            val now = System.currentTimeMillis()
            if (text.length >= 2 && text != baseline) {
                if (text != lastText) {
                    lastText = text
                    stable = 0
                    emit(LaneStatus.STREAMING, text = text)
                } else {
                    stable++
                    if (stable >= 2) {
                        emit(LaneStatus.DONE, text = text)
                        return
                    }
                }
                continue
            }
            if (lastText.isNotEmpty()) continue
            if (now - lastSubmitAt > 1500L) {
                val dismissedNow = evalRaw(wv, WebTargets.dismissConsentScript()).trim('"')
                if (dismissedNow.isNotEmpty()) {
                    delay(700L)
                    evalRaw(wv, WebTargets.submitScript(provider))
                    submitTries++
                    lastSubmitAt = System.currentTimeMillis()
                    continue
                }
            }
            if (now - sentAt > 3200L && submitTries < 8 && now - lastSubmitAt > 4000L) {
                val ready = evalRaw(wv, WebTargets.readyStateScript()).trim('"')
                if (ready == "complete") {
                    val stillFilled = evalRaw(wv, WebTargets.composerFilledScript(provider)).trim('"') == "true"
                    if (stillFilled) {
                        if (submitTries % 2 == 0) evalRaw(wv, WebTargets.submitScript(provider))
                        else evalRaw(wv, WebTargets.enterScript(provider))
                        submitTries++
                        lastSubmitAt = now
                    }
                }
            }
            if (now - sentAt > 45_000L) {
                val stillFilled = evalRaw(wv, WebTargets.composerFilledScript(provider)).trim('"') == "true"
                fail(
                    if (stillFilled) "Couldn't send in ${provider.displayName} web. Open Web apps and try there."
                    else "${provider.displayName} web didn't reply. Open Web apps to check it, then Retry.",
                )
                return
            }
        }
        if (lastText.isNotEmpty()) emit(LaneStatus.DONE, text = lastText)
        else fail("Timed out waiting for ${provider.displayName} web.")
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        fail(e.message?.take(120) ?: "Web relay failed")
    }
}
