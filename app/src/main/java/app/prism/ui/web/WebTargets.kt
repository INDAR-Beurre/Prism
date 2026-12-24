package app.prism.ui.web

import app.prism.core.model.ProviderId

/**
 * Web endpoints, browser identity and composer selectors for the embedded provider web apps.
 * Kept free of Android imports so it can be unit-tested on the JVM.
 */
object WebTargets {
    fun homeUrl(provider: ProviderId): String = when (provider) {
        ProviderId.CHATGPT -> "https://chatgpt.com/"
        ProviderId.CLAUDE -> "https://claude.ai/new"
        ProviderId.GEMINI -> "https://gemini.google.com/app"
    }

    fun host(provider: ProviderId): String = when (provider) {
        ProviderId.CHATGPT -> "chatgpt.com"
        ProviderId.CLAUDE -> "claude.ai"
        ProviderId.GEMINI -> "gemini.google.com"
    }

    /**
     * Mobile Chrome identity. Android WebView's default UA carries "; wv" and "Version/4.0",
     * which makes several sites serve a degraded page or refuse the client entirely.
     */
    const val MOBILE_UA =
        "Mozilla/5.0 (Linux; Android 14; Pixel 8 Pro) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"

    const val DESKTOP_UA =
        "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"

    fun userAgent(desktop: Boolean): String = if (desktop) DESKTOP_UA else MOBILE_UA

    /** Composer candidates per provider, most specific first. */
    fun composerSelectors(provider: ProviderId): List<String> = when (provider) {
        ProviderId.CHATGPT -> listOf(
            "#prompt-textarea",
            "#mobile-composer-prompt",
            "textarea[placeholder*='Ask' i]",
            "textarea[data-id]",
            "div[contenteditable='true']",
        )
        ProviderId.CLAUDE -> listOf(
            "div[contenteditable='true'][data-testid*='input' i]",
            "[data-testid='chat-input']",
            "div[contenteditable='true']",
        )
        ProviderId.GEMINI -> listOf(
            "rich-textarea .ql-editor",
            "rich-textarea[contenteditable='true']",
            "div.ql-editor[contenteditable='true']",
            "div[contenteditable='true']",
        )
    }

    /**
     * JavaScript that returns the text of the newest assistant reply currently in the DOM,
     * or an empty string when none is visible yet. Selectors are tried most specific first
     * because each provider ships different markup on mobile web.
     */
    fun replyScript(provider: ProviderId): String {
        val selectors = when (provider) {
            ProviderId.CHATGPT -> listOf(
                "main ol[role=list] > li[data-message-role=assistant]",
                "main ol[role=list] > li[data-message-role='assistant']",
                "[data-message-author-role='assistant']",
                "div[data-message-role='assistant']",
            )
            ProviderId.CLAUDE -> listOf(
                "[data-testid='assistant-message']",
                "[data-testid*='assistant' i]",
                "div.font-claude-message",
                "div[data-is-streaming]",
            )
            ProviderId.GEMINI -> listOf(
                "model-response message-content",
                "model-response .markdown",
                "message-content.model-response-text",
                "model-response",
            )
        }
        val list = selectors.joinToString(",") { "\"$it\"" }
        return """
            (function(){
              try {
                var list = [$list];
                for (var s = 0; s < list.length; s++) {
                  var els = document.querySelectorAll(list[s]);
                  if (!els || els.length === 0) continue;
                  var el = els[els.length - 1];
                  var r = el.getBoundingClientRect();
                  if (r.width < 40 || r.height < 10) continue;
                  var txt = (el.innerText || '').trim();
                  if (txt.length >= 1) return txt;
                }
              } catch (e) {}
              return '';
            })();
        """.trimIndent()
    }

    /**
     * JavaScript that returns the newest user message text on the provider page, or "".
     * Paired with [replyScript] so a web reply is filed under the question actually asked there.
     */
    fun userPromptScript(provider: ProviderId): String {
        val selectors = when (provider) {
            ProviderId.CHATGPT -> listOf(
                "main ol[role=list] > li[data-message-role=user]",
                "[data-message-author-role='user']",
            )
            ProviderId.CLAUDE -> listOf(
                "[data-testid='user-message']",
                "div[data-testid*='user-message' i]",
            )
            ProviderId.GEMINI -> listOf(
                "user-query .query-text",
                "user-query",
            )
        }
        val list = selectors.joinToString(",") { "\"$it\"" }
        return """
            (function(){
              try {
                var list = [$list];
                for (var s = 0; s < list.length; s++) {
                  var els = document.querySelectorAll(list[s]);
                  if (!els || els.length === 0) continue;
                  var el = els[els.length - 1];
                  var txt = (el.innerText || '').trim();
                  if (txt.length >= 1) return txt;
                }
              } catch (e) {}
              return '';
            })();
        """.trimIndent()
    }

    /** True when [url] belongs to the provider's own web app (used to scope prefill to the real page). */
    fun isProviderHost(provider: ProviderId, url: String?): Boolean {
        val u = url ?: return false
        return u.startsWith("https://") && u.contains(host(provider), ignoreCase = true)
    }

    /**
     * Best-effort prefill: inserts [prompt] into the first composer found on the page, fires the
     * right input events for React/ProseMirror/Quill, and returns true when a composer was filled.
     * Never submits the form.
     */
    fun prefillScript(provider: ProviderId, prompt: String): String {
        val selectors = composerSelectors(provider).joinToString(",") { "\"$it\"" }
        return """
            (function(){
              try {
                var p = ${jsString(prompt)};
                var list = [$selectors];
                for (var s = 0; s < list.length; s++) {
                  var els = document.querySelectorAll(list[s]);
                  for (var i = 0; i < els.length; i++) {
                    var el = els[i];
                    var r = el.getBoundingClientRect();
                    if (r.width < 40 || r.height < 10) continue;
                    el.focus();
                    if (el.tagName === 'TEXTAREA' || el.tagName === 'INPUT') {
                      var proto = el.tagName === 'TEXTAREA' ? HTMLTextAreaElement.prototype : HTMLInputElement.prototype;
                      var setter = Object.getOwnPropertyDescriptor(proto, 'value').set;
                      setter.call(el, p);
                      el.dispatchEvent(new Event('input', {bubbles: true}));
                      return true;
                    }
                    el.textContent = '';
                    var ok = false;
                    try { ok = document.execCommand('insertText', false, p); } catch (e) {}
                    if (!ok) {
                      el.textContent = p;
                      try {
                        el.dispatchEvent(new InputEvent('input', {bubbles: true, inputType: 'insertText', data: p}));
                      } catch (e2) {
                        el.dispatchEvent(new Event('input', {bubbles: true}));
                      }
                    }
                    el.dispatchEvent(new Event('change', {bubbles: true}));
                    return true;
                  }
                }
              } catch (e) {}
              return false;
            })();
        """.trimIndent()
    }

    /** Safe JavaScript double-quoted string literal (handles quotes, backslashes, line breaks). */
    fun jsString(value: String): String = buildString {
        append('"')
        for (c in value) {
            when (c) {
                '\\' -> append("\\\\")
                '"' -> append("\\\"")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                '\u2028' -> append("\\u2028")
                '\u2029' -> append("\\u2029")
                else -> if (c < ' ') append("\\u%04x".format(c.code)) else append(c)
            }
        }
        append('"')
    }
}
