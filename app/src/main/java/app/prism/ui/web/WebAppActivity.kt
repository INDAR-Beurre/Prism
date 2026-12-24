package app.prism.ui.web

import android.annotation.SuppressLint
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.os.Message
import android.webkit.CookieManager
import android.webkit.PermissionRequest
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebStorage
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.webkit.WebSettingsCompat
import androidx.webkit.WebViewFeature
import app.prism.core.model.ProviderId
import app.prism.ui.glass.ProviderMark
import app.prism.ui.theme.PrismTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume
import java.util.concurrent.atomic.AtomicInteger

/**
 * Full-screen host for the provider's own web app (chatgpt.com / claude.ai / gemini.google.com).
 *
 * Sessions persist in the app's WebView cookie jar, so you sign in once per provider.
 * Chrome-mobile UA, third-party cookies, DOM storage, popups redirected into the main view,
 * file uploads, microphone for voice, algorithmic darkening and a desktop-site toggle are enabled.
 */
class WebAppActivity : ComponentActivity() {
    internal var pendingFileCallback: ValueCallback<Array<Uri>>? = null
    internal var pendingPermission: PermissionRequest? = null

    private val fileLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val cb = pendingFileCallback
        pendingFileCallback = null
        val data = result.data
        val uris: Array<Uri> = when {
            result.resultCode != Activity.RESULT_OK || data == null -> emptyArray()
            data.clipData != null && data.clipData!!.itemCount > 0 ->
                Array(data.clipData!!.itemCount) { data.clipData!!.getItemAt(it).uri }
            data.data != null -> arrayOf(data.data!!)
            else -> emptyArray()
        }
        cb?.onReceiveValue(uris)
    }

    private val audioLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        val req = pendingPermission
        pendingPermission = null
        if (granted && req != null) req.grant(arrayOf(PermissionRequest.RESOURCE_AUDIO_CAPTURE))
        else req?.deny()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val provider = ProviderId.entries.firstOrNull { it.name == intent.getStringExtra(EXTRA_PROVIDER) } ?: ProviderId.CHATGPT
        val prompt = intent.getStringExtra(EXTRA_PROMPT).orEmpty()
        setContent {
            PrismTheme { WebScreen(provider = provider, initialPrompt = prompt, activity = this) }
        }
    }

    internal fun openFileChooser(params: WebChromeClient.FileChooserParams?) {
        pendingFileCallback?.onReceiveValue(null)
        pendingFileCallback = null
        val intent = params?.createIntent() ?: Intent(Intent.ACTION_GET_CONTENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
        }
        openFileIntent(intent)
    }

    private fun openFileIntent(intent: Intent) {
        try {
            fileLauncher.launch(intent)
        } catch (e: Exception) {
            val fallback = Intent(Intent.ACTION_GET_CONTENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "*/*"
            }
            try {
                fileLauncher.launch(fallback)
            } catch (e2: Exception) {
                pendingFileCallback?.onReceiveValue(null)
                pendingFileCallback = null
            }
        }
    }

    internal fun requestAudioPermission(request: PermissionRequest) {
        pendingPermission = request
        audioLauncher.launch(android.Manifest.permission.RECORD_AUDIO)
    }

    companion object {
        const val EXTRA_PROVIDER = "provider"
        const val EXTRA_PROMPT = "prompt"

        fun intent(context: Context, provider: ProviderId, prompt: String = ""): Intent =
            Intent(context, WebAppActivity::class.java)
                .putExtra(EXTRA_PROVIDER, provider.name)
                .putExtra(EXTRA_PROMPT, prompt)
    }
}

@SuppressLint("SetJavaScriptEnabled")
private fun configureWebView(
    webView: WebView,
    provider: ProviderId,
    desktop: Boolean,
    activity: WebAppActivity,
    onProgress: (Int) -> Unit,
    onError: (String?, Boolean) -> Unit,
    onPageFinished: (WebView, String?) -> Unit,
) {
    webView.setBackgroundColor(android.graphics.Color.TRANSPARENT)
    webView.settings.apply {
        javaScriptEnabled = true
        domStorageEnabled = true
        databaseEnabled = true
        javaScriptCanOpenWindowsAutomatically = true
        setSupportMultipleWindows(true)
        mediaPlaybackRequiresUserGesture = false
        userAgentString = WebTargets.userAgent(desktop)
        useWideViewPort = true
        loadWithOverviewMode = true
        setSupportZoom(true)
        builtInZoomControls = true
        displayZoomControls = false
        allowFileAccess = false
        allowContentAccess = true
        mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW
        safeBrowsingEnabled = true
        cacheMode = android.webkit.WebSettings.LOAD_DEFAULT
        if (WebViewFeature.isFeatureSupported(WebViewFeature.ALGORITHMIC_DARKENING)) {
            WebSettingsCompat.setAlgorithmicDarkeningAllowed(this, true)
        }
    }
    CookieManager.getInstance().apply {
        setAcceptCookie(true)
        setAcceptThirdPartyCookies(webView, true)
    }
    webView.webViewClient = object : WebViewClient() {
        override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
            val uri = request.url
            val scheme = uri.scheme?.lowercase() ?: return true
            if (scheme == "http" || scheme == "https") return false
            return try {
                val intent = if (scheme == "intent") {
                    Intent.parseUri(uri.toString(), Intent.URI_INTENT_SCHEME).apply {
                        addCategory(Intent.CATEGORY_BROWSABLE)
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                } else {
                    Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                activity.startActivity(intent)
                true
            } catch (e: ActivityNotFoundException) {
                if (scheme == "intent") {
                    try {
                        val fallback = Intent.parseUri(uri.toString(), Intent.URI_INTENT_SCHEME).getStringExtra("browser_fallback_url")
                        if (!fallback.isNullOrBlank()) view.loadUrl(fallback)
                    } catch (ignored: Exception) {
                    }
                }
                true
            } catch (e: Exception) {
                true
            }
        }

        override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
            onError(null, false)
            super.onPageStarted(view, url, favicon)
        }

        override fun onPageFinished(view: WebView, url: String?) {
            onProgress(100)
            onPageFinished(view, url)
            super.onPageFinished(view, url)
        }

        override fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) {
            if (request.isForMainFrame) {
                onError(error.description?.toString()?.takeIf { it.isNotBlank() } ?: "Offline", true)
            }
            super.onReceivedError(view, request, error)
        }

        override fun onReceivedHttpError(view: WebView, request: WebResourceRequest, errorResponse: android.webkit.WebResourceResponse) {
            // Subresource and Cloudflare challenge responses must not replace the page; only surface
            // a fatal error when the main document fails with no usable body.
            super.onReceivedHttpError(view, request, errorResponse)
        }
    }
    webView.webChromeClient = object : WebChromeClient() {
        override fun onProgressChanged(view: WebView?, newProgress: Int) {
            onProgress(newProgress)
        }

        override fun onShowFileChooser(
            webView: WebView?,
            filePathCallback: ValueCallback<Array<Uri>>?,
            fileChooserParams: FileChooserParams?,
        ): Boolean {
            activity.pendingFileCallback = filePathCallback
            activity.openFileChooser(fileChooserParams)
            return true
        }

        override fun onCreateWindow(view: WebView?, isDialog: Boolean, isUserGesture: Boolean, resultMsg: Message?): Boolean {
            val main = view ?: return false
            val ctx = main.context
            val popup = WebView(ctx)
            configureWebView(
                webView = popup,
                provider = provider,
                desktop = desktop,
                activity = activity,
                onProgress = {},
                onError = { _, _ -> },
                onPageFinished = { _, _ -> },
            )
            popup.webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(v: WebView, request: WebResourceRequest): Boolean {
                    main.loadUrl(request.url.toString())
                    popup.destroy()
                    return true
                }

                override fun onPageStarted(v: WebView?, url: String?, favicon: Bitmap?) {
                    if (!url.isNullOrBlank() && url != "about:blank") {
                        main.loadUrl(url)
                        popup.destroy()
                    }
                }

                override fun onPageFinished(v: WebView?, url: String?) {
                    if (!url.isNullOrBlank() && url != "about:blank") {
                        main.loadUrl(url)
                        popup.destroy()
                    }
                }
            }
            val transport = resultMsg?.obj as? WebView.WebViewTransport ?: return false
            transport.webView = popup
            resultMsg.sendToTarget()
            return true
        }

        override fun onPermissionRequest(request: PermissionRequest?) {
            if (request == null) return
            val wantsAudio = request.resources.contains(PermissionRequest.RESOURCE_AUDIO_CAPTURE)
            if (wantsAudio) {
                val granted = ContextCompat.checkSelfPermission(activity, android.Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                if (granted) request.grant(arrayOf(PermissionRequest.RESOURCE_AUDIO_CAPTURE))
                else activity.requestAudioPermission(request)
            } else {
                request.deny()
            }
        }

        override fun onPermissionRequestCanceled(request: PermissionRequest?) {
            if (activity.pendingPermission === request) activity.pendingPermission = null
        }
    }
}

@Composable
private fun WebScreen(provider: ProviderId, initialPrompt: String, activity: WebAppActivity) {
    val context = LocalContext.current
    val scheme = MaterialTheme.colorScheme
    val prefs = remember { context.getSharedPreferences("prism_web", Context.MODE_PRIVATE) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var desktop by remember { mutableStateOf(prefs.getBoolean("desktop_${provider.name}", false)) }
    var progress by remember { mutableIntStateOf(0) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var menuOpen by remember { mutableStateOf(false) }
    var confirmClear by remember { mutableStateOf(false) }
    var openLinkDialog by remember { mutableStateOf(false) }
    var linkInput by remember { mutableStateOf("") }
    var webKey by remember { mutableIntStateOf(0) }
    var currentUrl by remember { mutableStateOf(WebTargets.homeUrl(provider)) }
    var webView by remember { mutableStateOf<WebView?>(null) }
    val prefillAttempts = remember { AtomicInteger(0) }
    var prefilled by remember { mutableStateOf(false) }
    val lastPublished = remember { java.util.concurrent.atomic.AtomicReference("") }
    val startUrl = remember { WebTargets.homeUrl(provider) }

    // Poll the provider page for its newest user prompt + assistant reply and bridge the pair
    // into Compare. Resets when the page leaves the provider (sign-in, new chat, etc.).
    LaunchedEffect(webView, provider) {
        val wv = webView ?: return@LaunchedEffect
        val replyJs = WebTargets.replyScript(provider)
        val userJs = WebTargets.userPromptScript(provider)
        val gson = com.google.gson.Gson()

        suspend fun eval(script: String): String {
            val raw = withContext(Dispatchers.Main.immediate) {
                withTimeoutOrNull(1500L) {
                    suspendCancellableCoroutine<String?> { cont ->
                        try {
                            wv.evaluateJavascript(script) { value ->
                                if (cont.isActive) cont.resume(value)
                            }
                        } catch (e: Exception) {
                            if (cont.isActive) cont.resume(null)
                        }
                    }
                }
            }
            if (raw.isNullOrBlank() || raw == "null" || raw == "\"\"") return ""
            return runCatching { gson.fromJson(raw, String::class.java) }.getOrNull()?.trim().orEmpty()
        }

        var baseline = ""
        var lastUrl = ""
        var primed = false

        while (true) {
            kotlinx.coroutines.delay(1500L)
            if (webView !== wv) break
            val url = wv.url ?: continue
            if (!WebTargets.isProviderHost(provider, url)) {
                lastPublished.set("")
                primed = false
                baseline = ""
                lastUrl = ""
                continue
            }
            val pageKey = url.substringBefore('#').substringBefore('?')
            if (pageKey != lastUrl) {
                // New page or conversation: treat whatever reply is already present as the
                // baseline and only report answers that appear after this point.
                lastUrl = pageKey
                primed = false
                lastPublished.set("")
                baseline = eval(replyJs)
                primed = true
                continue
            }
            if (!primed) {
                baseline = eval(replyJs)
                primed = true
                continue
            }
            val reply = eval(replyJs)
            if (reply.length < 2) continue
            if (reply == baseline || reply == lastPublished.get()) continue
            val asked = eval(userJs).ifBlank { initialPrompt }
            lastPublished.set(reply)
            WebReplyBus.publish(WebReply(provider, asked, reply))
        }
    }

    BackHandler {
        val wv = webView
        if (wv != null && wv.canGoBack()) wv.goBack() else activity.finish()
    }

    // Copy the question once so even if the site blocks scripted input the user can paste it.
    LaunchedEffect(initialPrompt) {
        if (initialPrompt.isNotBlank()) {
            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cm.setPrimaryClip(ClipData.newPlainText("Question", initialPrompt))
        }
    }

    // Apply the desktop-site preference only when it changes after the first load.
    LaunchedEffect(desktop) {
        val wv = webView ?: return@LaunchedEffect
        val wanted = WebTargets.userAgent(desktop)
        if (wv.settings.userAgentString != wanted) {
            wv.settings.userAgentString = wanted
            error = null
            wv.reload()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            CookieManager.getInstance().flush()
            activity.pendingFileCallback?.onReceiveValue(null)
            activity.pendingFileCallback = null
            activity.pendingPermission?.deny()
            activity.pendingPermission = null
        }
    }

    fun openExternal(url: String) {
        try {
            CustomTabsIntent.Builder().setShowTitle(true).build().launchUrl(context, Uri.parse(url))
        } catch (e: Exception) {
            try {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            } catch (ignored: Exception) {
            }
        }
    }

    Surface(modifier = Modifier.fillMaxSize(), color = scheme.surface) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Minimal browser chrome: back · brand + name · reload · menu
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(scheme.surface)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .height(56.dp)
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = {
                    val wv = webView
                    if (wv != null && wv.canGoBack()) wv.goBack() else activity.finish()
                }, modifier = Modifier.size(44.dp)) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = scheme.onSurface, modifier = Modifier.size(21.dp))
                }
                ProviderMark(provider = provider, size = 20.dp, color = provider.brandColor)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = provider.displayName,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.5.sp, fontWeight = FontWeight.SemiBold),
                    color = scheme.onSurface,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                IconButton(
                    onClick = {
                        error = null
                        webView?.let { wv -> if (wv.url.isNullOrBlank()) wv.loadUrl(startUrl) else wv.reload() }
                            ?: run { webKey++ }
                    },
                    modifier = Modifier.size(44.dp),
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Reload", tint = scheme.onSurfaceVariant, modifier = Modifier.size(19.dp))
                }
                Box {
                    IconButton(onClick = { menuOpen = true }, modifier = Modifier.size(44.dp)) {
                        Icon(Icons.Filled.MoreVert, contentDescription = "More", tint = scheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }, containerColor = scheme.surfaceContainerHigh) {
                        DropdownMenuItem(
                            text = { Text("Desktop site", style = MaterialTheme.typography.bodyMedium) },
                            leadingIcon = { Icon(if (desktop) Icons.Filled.Check else Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            onClick = {
                                desktop = !desktop
                                prefs.edit().putBoolean("desktop_${provider.name}", desktop).apply()
                                menuOpen = false
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Open in browser", style = MaterialTheme.typography.bodyMedium) },
                            leadingIcon = { Icon(Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            onClick = { menuOpen = false; openExternal(currentUrl.takeIf { it.startsWith("http") } ?: startUrl) },
                        )
                        DropdownMenuItem(
                            text = { Text("Copy link", style = MaterialTheme.typography.bodyMedium) },
                            leadingIcon = { Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            onClick = {
                                menuOpen = false
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(ClipData.newPlainText("Link", currentUrl))
                                scope.launch { snackbar.showSnackbar("Link copied") }
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Open link…", style = MaterialTheme.typography.bodyMedium) },
                            leadingIcon = { Icon(Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            onClick = { menuOpen = false; linkInput = ""; openLinkDialog = true },
                        )
                        DropdownMenuItem(
                            text = { Text("Clear site data", style = MaterialTheme.typography.bodyMedium, color = scheme.error) },
                            leadingIcon = { Icon(Icons.Outlined.DeleteOutline, contentDescription = null, tint = scheme.error, modifier = Modifier.size(18.dp)) },
                            onClick = { menuOpen = false; confirmClear = true },
                        )
                    }
                }
            }

            if (loading && progress in 1..99) {
                LinearProgressIndicator(
                    progress = { progress / 100f },
                    modifier = Modifier.fillMaxWidth().height(2.dp),
                    color = scheme.primary,
                    trackColor = scheme.surfaceContainerHighest,
                )
            } else {
                Spacer(Modifier.height(2.dp))
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .imePadding()
                    .navigationBarsPadding(),
            ) {
                if (error != null) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 32.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "Can't reach ${provider.displayName}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = scheme.onSurface,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = error.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(18.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Button(onClick = {
                                error = null
                                val wv = webView
                                if (wv == null) webKey++ else wv.loadUrl(currentUrl.takeIf { it.startsWith("http") } ?: startUrl)
                            }, shape = RoundedCornerShape(24.dp)) { Text("Retry") }
                            TextButton(onClick = { openExternal(currentUrl.takeIf { it.startsWith("http") } ?: startUrl) }) { Text("Open in browser") }
                        }
                    }
                } else {
                    key(webKey) {
                        AndroidView(
                            modifier = Modifier.fillMaxSize(),
                            factory = { ctx ->
                                // Hosting the WebView inside a FrameLayout avoids a Compose AndroidView
                                // measure quirk on some WebView builds where the layout viewport
                                // height collapses to 0 (100vh = 0), which breaks Gemini's layout.
                                val host = android.widget.FrameLayout(ctx)
                                val wv = WebView(ctx)
                                host.addView(wv, android.widget.FrameLayout.LayoutParams(
                                    android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                                    android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                                ))
                                wv.apply {
                                    configureWebView(
                                        webView = this,
                                        provider = provider,
                                        desktop = desktop,
                                        activity = activity,
                                        onProgress = { p ->
                                            progress = p
                                            if (p >= 100) loading = false else if (p > 0) loading = true
                                        },
                                        onError = { msg, isFatal ->
                                            if (isFatal) {
                                                error = msg
                                                loading = false
                                            } else if (msg == null) {
                                                error = null
                                            }
                                        },
                                        onPageFinished = { wv, url ->
                                            loading = false
                                            if (!url.isNullOrBlank() && url.startsWith("http")) currentUrl = url
                                            if (initialPrompt.isNotBlank() && !prefilled && WebTargets.isProviderHost(provider, url)) {
                                                // Composer hydration can take several seconds (cookie banners, JS boot).
                                                // Poll up to ~18s before falling back to the clipboard suggestion.
                                                fun attempt() {
                                                    if (prefilled || prefillAttempts.get() >= 18) {
                                                        if (!prefilled) scope.launch { snackbar.showSnackbar("Question copied — long-press to paste") }
                                                        return
                                                    }
                                                    prefillAttempts.incrementAndGet()
                                                    wv.evaluateJavascript(WebTargets.prefillScript(provider, initialPrompt)) { result ->
                                                        if (result?.trim('"') == "true") prefilled = true
                                                        else wv.postDelayed({ attempt() }, 1000L)
                                                    }
                                                }
                                                wv.postDelayed({ attempt() }, 900L)
                                            }
                                        },
                                    )
                                    currentUrl = startUrl
                                    webView = this@apply
                                    loadUrl(startUrl)
                                }
                                host
                            },
                            update = { /* state handled by callbacks */ },
                            onRelease = { host ->
                                val wv = host.getChildAt(0) as? WebView
                                host.removeAllViews()
                                if (wv != null) {
                                    if (webView === wv) webView = null
                                    wv.stopLoading()
                                    wv.destroy()
                                }
                            },
                        )
                    }
                }
                SnackbarHost(
                    hostState = snackbar,
                    modifier = Modifier.align(Alignment.BottomCenter).padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }
        }
    }

    if (openLinkDialog) {
        AlertDialog(
            onDismissRequest = { openLinkDialog = false },
            title = { Text("Open link") },
            text = {
                OutlinedTextField(
                    value = linkInput,
                    onValueChange = { linkInput = it },
                    singleLine = true,
                    placeholder = { Text("https://…") },
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(
                    enabled = linkInput.isNotBlank(),
                    onClick = {
                        var u = linkInput.trim()
                        if (!u.startsWith("http://") && !u.startsWith("https://")) u = "https://$u"
                        openLinkDialog = false
                        error = null
                        currentUrl = u
                        val wv = webView
                        if (wv == null) webKey++ else wv.loadUrl(u)
                    },
                ) { Text("Open") }
            },
            dismissButton = { TextButton(onClick = { openLinkDialog = false }) { Text("Cancel") } },
        )
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("Clear web data?") },
            text = { Text("Signs out of all embedded web apps and removes their local data on this device.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmClear = false
                    CookieManager.getInstance().removeAllCookies(null)
                    CookieManager.getInstance().flush()
                    WebStorage.getInstance().deleteAllData()
                    val wv = webView
                    wv?.clearCache(true)
                    wv?.clearHistory()
                    currentUrl = startUrl
                    webKey++
                }) { Text("Clear", color = scheme.error) }
            },
            dismissButton = { TextButton(onClick = { confirmClear = false }) { Text("Cancel") } },
        )
    }
}
