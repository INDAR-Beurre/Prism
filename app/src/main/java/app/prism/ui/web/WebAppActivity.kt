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
import android.view.View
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
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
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
            PrismTheme { WebScreen(initialProvider = provider, initialPrompt = prompt, activity = this) }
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
    desktop: () -> Boolean,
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
        userAgentString = WebTargets.userAgent(desktop())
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

/** Per-provider web app state: each tab keeps its own WebView alive across switches. */
private class WebTabState(val provider: ProviderId) {
    var webView by mutableStateOf<WebView?>(null)
    var currentUrl by mutableStateOf(WebTargets.homeUrl(provider))
    var progress by mutableIntStateOf(0)
    var loading by mutableStateOf(true)
    var error by mutableStateOf<String?>(null)
    var desktop by mutableStateOf(false)
    var prefilled by mutableStateOf(false)
    var prefillAttempts by mutableIntStateOf(0)
    var baseline: String = ""
    var lastUrl: String = ""
    var primed: Boolean = false
    val lastPublished = java.util.concurrent.atomic.AtomicReference("")
}

@Composable
private fun WebTabBar(active: ProviderId, onSelect: (ProviderId) -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val fraction by animateFloatAsState(
        targetValue = ProviderId.entries.indexOf(active).toFloat(),
        animationSpec = spring(dampingRatio = 0.76f, stiffness = 430f),
        label = "webTabFraction",
    )
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(top = 2.dp, bottom = 8.dp)
            .height(44.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(scheme.surfaceContainerHigh),
    ) {
        val slot = maxWidth / 3f
        val density = LocalDensity.current
        Box(
            modifier = Modifier
                .offset { IntOffset(with(density) { (slot * fraction + 3.dp).toPx() }.toInt(), 0) }
                .padding(vertical = 3.dp)
                .width(slot - 6.dp)
                .fillMaxHeight()
                .clip(RoundedCornerShape(19.dp))
                .background(scheme.primary),
        )
        Row(Modifier.fillMaxSize()) {
            ProviderId.entries.forEach { p ->
                val selected = p == active
                val fg by animateColorAsState(
                    if (selected) scheme.onPrimary else scheme.onSurfaceVariant,
                    label = "webTabFg",
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                            indication = null,
                            role = Role.Tab,
                            onClick = { onSelect(p) },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        ProviderMark(provider = p, size = 15.dp, color = if (selected) scheme.onPrimary else p.brandColor)
                        Text(
                            text = p.displayName,
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp, fontWeight = FontWeight.SemiBold),
                            color = fg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WebScreen(initialProvider: ProviderId, initialPrompt: String, activity: WebAppActivity) {
    val context = LocalContext.current
    val scheme = MaterialTheme.colorScheme
    val prefs = remember { context.getSharedPreferences("prism_web", Context.MODE_PRIVATE) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var activeName by rememberSaveable { mutableStateOf(initialProvider.name) }
    val active = ProviderId.entries.firstOrNull { it.name == activeName } ?: ProviderId.CHATGPT
    val tabs = remember {
        ProviderId.entries.associateWith { p ->
            WebTabState(p).also { s -> s.desktop = prefs.getBoolean("desktop_${p.name}", false) }
        }
    }
    val activeTab = tabs.getValue(active)

    var menuOpen by remember { mutableStateOf(false) }
    var confirmClear by remember { mutableStateOf(false) }
    var openLinkDialog by remember { mutableStateOf(false) }
    var linkInput by remember { mutableStateOf("") }
    var container by remember { mutableStateOf<android.widget.FrameLayout?>(null) }
    var promptText by remember { mutableStateOf(initialPrompt) }
    var promptVersion by remember { mutableIntStateOf(0) }
    var editPromptOpen by remember { mutableStateOf(false) }
    var editDraft by remember { mutableStateOf("") }

    // Copy the question once so even if the site blocks scripted input the user can paste it.
    LaunchedEffect(initialPrompt) {
        if (initialPrompt.isNotBlank()) {
            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cm.setPrimaryClip(ClipData.newPlainText("Question", initialPrompt))
        }
    }

    // Insert [text] into the provider's web composer (never submits). Polls up to ~18s because
    // the composer hydrates after page load; falls back to the clipboard suggestion.
    fun prefillInto(p: ProviderId, view: WebView, text: String) {
        val state = tabs.getValue(p)
        if (text.isBlank() || state.prefilled) return
        fun attempt() {
            if (state.prefilled || state.prefillAttempts >= 18) {
                if (!state.prefilled) scope.launch { snackbar.showSnackbar("Question copied — long-press to paste") }
                return
            }
            state.prefillAttempts += 1
            view.evaluateJavascript(WebTargets.prefillScript(p, text)) { result ->
                if (result?.trim('"') == "true") state.prefilled = true
                else view.postDelayed({ attempt() }, 1000L)
            }
        }
        view.postDelayed({ attempt() }, 900L)
    }

    // Create (lazily) and show the active provider's WebView; keep the others alive but hidden
    // so switching tabs is instant and preserves scroll position and in-flight replies.
    LaunchedEffect(active, container, promptVersion) {
        val host = container ?: return@LaunchedEffect
        ProviderId.entries.forEach { p ->
            if (p != active) {
                tabs.getValue(p).webView?.let { other ->
                    other.visibility = View.GONE
                    other.clearFocus()
                }
            }
        }
        val state = tabs.getValue(active)
        var wv = state.webView
        if (wv == null) {
            val created = WebView(host.context)
            host.addView(
                created,
                android.widget.FrameLayout.LayoutParams(
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                ),
            )
            state.webView = created
            configureWebView(
                webView = created,
                provider = active,
                desktop = { state.desktop },
                activity = activity,
                onProgress = { p ->
                    state.progress = p
                    state.loading = p < 100
                },
                onError = { msg, isFatal ->
                    if (isFatal) {
                        state.error = msg
                        state.loading = false
                    } else if (msg == null) {
                        state.error = null
                    }
                },
                onPageFinished = { view, url ->
                    state.loading = false
                    if (!url.isNullOrBlank() && url.startsWith("http")) state.currentUrl = url
                    if (promptText.isNotBlank() && !state.prefilled && WebTargets.isProviderHost(active, url)) {
                        prefillInto(active, view, promptText)
                    }
                },
            )
            created.loadUrl(state.currentUrl)
            wv = created
        }
        wv.visibility = View.VISIBLE
        if (promptText.isNotBlank() && !state.prefilled && WebTargets.isProviderHost(active, wv.url)) {
            prefillInto(active, wv, promptText)
        }
    }

    // Poll every live provider page for its newest user prompt + assistant reply and bridge the
    // pair into Compare. Resets per tab when the page leaves the provider or opens a new chat.
    LaunchedEffect(Unit) {
        val gson = com.google.gson.Gson()
        suspend fun eval(wv: WebView, script: String): String {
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

        while (true) {
            kotlinx.coroutines.delay(1500L)
            ProviderId.entries.forEach { p ->
                val state = tabs.getValue(p)
                val wv = state.webView ?: return@forEach
                val url = wv.url ?: return@forEach
                if (!WebTargets.isProviderHost(p, url)) {
                    state.lastPublished.set("")
                    state.primed = false
                    state.baseline = ""
                    state.lastUrl = ""
                    return@forEach
                }
                val pageKey = url.substringBefore('#').substringBefore('?')
                if (pageKey != state.lastUrl) {
                    // New page or conversation: treat whatever reply is already present as the
                    // baseline and only report answers that appear after this point.
                    state.lastUrl = pageKey
                    state.primed = false
                    state.lastPublished.set("")
                    state.baseline = eval(wv, WebTargets.replyScript(p))
                    state.primed = true
                    return@forEach
                }
                if (!state.primed) {
                    state.baseline = eval(wv, WebTargets.replyScript(p))
                    state.primed = true
                    return@forEach
                }
                val reply = eval(wv, WebTargets.replyScript(p))
                if (reply.length < 2) return@forEach
                if (reply == state.baseline || reply == state.lastPublished.get()) return@forEach
                val asked = eval(wv, WebTargets.userPromptScript(p)).ifBlank { initialPrompt }
                state.lastPublished.set(reply)
                WebReplyBus.publish(WebReply(p, asked, reply))
            }
        }
    }

    BackHandler {
        val wv = activeTab.webView
        if (wv != null && wv.canGoBack()) wv.goBack() else activity.finish()
    }

    DisposableEffect(Unit) {
        onDispose {
            CookieManager.getInstance().flush()
            activity.pendingFileCallback?.onReceiveValue(null)
            activity.pendingFileCallback = null
            activity.pendingPermission?.deny()
            activity.pendingPermission = null
            tabs.values.forEach { state ->
                state.webView?.let { wv ->
                    state.webView = null
                    wv.stopLoading()
                    wv.destroy()
                }
            }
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
            // Minimal browser chrome: back · title · reload · menu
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
                    val wv = activeTab.webView
                    if (wv != null && wv.canGoBack()) wv.goBack() else activity.finish()
                }, modifier = Modifier.size(44.dp)) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = scheme.onSurface, modifier = Modifier.size(21.dp))
                }
                Text(
                    text = "Web apps",
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.5.sp, fontWeight = FontWeight.SemiBold),
                    color = scheme.onSurface,
                    modifier = Modifier.weight(1f).padding(start = 6.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                IconButton(
                    onClick = { editDraft = promptText; editPromptOpen = true },
                    modifier = Modifier.size(44.dp),
                ) {
                    Icon(Icons.Filled.Edit, contentDescription = "Edit prompt", tint = scheme.onSurfaceVariant, modifier = Modifier.size(19.dp))
                }
                IconButton(
                    onClick = {
                        activeTab.error = null
                        val wv = activeTab.webView
                        if (wv != null) {
                            if (wv.url.isNullOrBlank()) wv.loadUrl(activeTab.currentUrl) else wv.reload()
                        }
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
                            leadingIcon = { Icon(if (activeTab.desktop) Icons.Filled.Check else Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            onClick = {
                                activeTab.desktop = !activeTab.desktop
                                prefs.edit().putBoolean("desktop_${active.name}", activeTab.desktop).apply()
                                menuOpen = false
                                val wv = activeTab.webView
                                val wanted = WebTargets.userAgent(activeTab.desktop)
                                if (wv != null && wv.settings.userAgentString != wanted) {
                                    wv.settings.userAgentString = wanted
                                    activeTab.error = null
                                    wv.reload()
                                }
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Open in browser", style = MaterialTheme.typography.bodyMedium) },
                            leadingIcon = { Icon(Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            onClick = { menuOpen = false; openExternal(activeTab.currentUrl.takeIf { it.startsWith("http") } ?: WebTargets.homeUrl(active)) },
                        )
                        DropdownMenuItem(
                            text = { Text("Copy link", style = MaterialTheme.typography.bodyMedium) },
                            leadingIcon = { Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            onClick = {
                                menuOpen = false
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(ClipData.newPlainText("Link", activeTab.currentUrl))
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

            // Model switcher: ChatGPT · Claude · Gemini, one screen, instant switching.
            WebTabBar(active = active, onSelect = { p -> activeName = p.name })

            if (activeTab.loading && activeTab.progress in 1..99) {
                LinearProgressIndicator(
                    progress = { activeTab.progress / 100f },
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
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx ->
                        // Hosting the WebViews inside a FrameLayout avoids a Compose AndroidView
                        // measure quirk on some WebView builds where the layout viewport
                        // height collapses to 0 (100vh = 0), which breaks Gemini's layout.
                        android.widget.FrameLayout(ctx).also { container = it }
                    },
                )
                activeTab.error?.let { message ->
                    Column(
                        modifier = Modifier.fillMaxSize().background(scheme.surface).padding(horizontal = 32.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "Can't reach ${active.displayName}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = scheme.onSurface,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = message,
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(18.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Button(onClick = {
                                activeTab.error = null
                                val wv = activeTab.webView
                                wv?.loadUrl(activeTab.currentUrl.takeIf { it.startsWith("http") } ?: WebTargets.homeUrl(active))
                            }, shape = RoundedCornerShape(24.dp)) { Text("Retry") }
                            TextButton(onClick = { openExternal(activeTab.currentUrl.takeIf { it.startsWith("http") } ?: WebTargets.homeUrl(active)) }) { Text("Open in browser") }
                        }
                    }
                }
                SnackbarHost(
                    hostState = snackbar,
                    modifier = Modifier.align(Alignment.BottomCenter).padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }
        }
    }

    if (editPromptOpen) {
        AlertDialog(
            onDismissRequest = { editPromptOpen = false },
            title = { Text("Edit prompt") },
            text = {
                OutlinedTextField(
                    value = editDraft,
                    onValueChange = { editDraft = it },
                    minLines = 3,
                    maxLines = 6,
                    placeholder = { Text("Prompt to insert in the web app") },
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(
                    enabled = editDraft.isNotBlank(),
                    onClick = {
                        editPromptOpen = false
                        promptText = editDraft.trim()
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText("Question", promptText))
                        // Re-insert the edited prompt into the active tab now, and into the other
                        // tabs as you switch to them.
                        tabs.values.forEach { s -> s.prefilled = false; s.prefillAttempts = 0 }
                        promptVersion += 1
                    },
                ) { Text("Insert") }
            },
            dismissButton = { TextButton(onClick = { editPromptOpen = false }) { Text("Cancel") } },
        )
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
                        activeTab.error = null
                        activeTab.currentUrl = u
                        activeTab.webView?.loadUrl(u)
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
                    tabs.values.forEach { state ->
                        val home = WebTargets.homeUrl(state.provider)
                        state.currentUrl = home
                        state.progress = 0
                        state.loading = true
                        state.error = null
                        state.prefilled = false
                        state.prefillAttempts = 0
                        state.baseline = ""
                        state.lastUrl = ""
                        state.primed = false
                        state.lastPublished.set("")
                        state.webView?.let { wv ->
                            wv.clearCache(true)
                            wv.clearHistory()
                            wv.loadUrl(home)
                        }
                    }
                }) { Text("Clear", color = scheme.error) }
            },
            dismissButton = { TextButton(onClick = { confirmClear = false }) { Text("Cancel") } },
        )
    }
}
