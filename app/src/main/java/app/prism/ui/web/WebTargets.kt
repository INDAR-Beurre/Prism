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
        ProviderId.DEEPSEEK -> "https://chat.deepseek.com/"
    }

    fun host(provider: ProviderId): String = when (provider) {
        ProviderId.CHATGPT -> "chatgpt.com"
        ProviderId.CLAUDE -> "claude.ai"
        ProviderId.GEMINI -> "gemini.google.com"
        ProviderId.DEEPSEEK -> "chat.deepseek.com"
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
        ProviderId.DEEPSEEK -> listOf(
            "#chat-input",
            "textarea#chat-input",
            "textarea[placeholder*='Message' i]",
            "textarea[placeholder*='DeepSeek' i]",
            "textarea",
            "div[contenteditable='true']",
        )
    }

    /** Send-button candidates per provider, most specific first; submitScript falls back to Enter. */
    fun sendButtonSelectors(provider: ProviderId): List<String> = when (provider) {
        ProviderId.CHATGPT -> listOf(
            "button[aria-label='Send message']",
            "button[data-testid='send-button']",
            "#composer-submit-button",
            "button[aria-label*='Send' i]",
        )
        ProviderId.CLAUDE -> listOf(
            "button[aria-label='Send message']",
            "button[aria-label*='Send' i]",
            "button[data-testid='send-button']",
        )
        ProviderId.GEMINI -> listOf(
            "button.send-button",
            "button[aria-label*='Send' i]",
            "button[mattooltip*='Send' i]",
        )
        ProviderId.DEEPSEEK -> listOf(
            "div[role='button'][class*='send' i]",
            "button[aria-label*='Send' i]",
            "[class*='send-btn']",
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
            ProviderId.DEEPSEEK -> listOf(
                ".ds-markdown",
                "[class*='ds-markdown']",
                "div[class*='markdown']",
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
            ProviderId.DEEPSEEK -> listOf(
                "[class*='user-message']",
                "[class*='userMessage']",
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

    /**
     * Best-effort submit: clicks the provider's visible, enabled send button, or falls back to
     * dispatching an Enter key sequence on the composer (works for React/Quill textareas).
     * Returns "click", "enter", or "" when no composer/button could be found.
     */
    fun submitScript(provider: ProviderId): String {
        val send = sendButtonSelectors(provider).joinToString(",") { "\"$it\"" }
        val composers = composerSelectors(provider).joinToString(",") { "\"$it\"" }
        return """
            (function(){
              try {
                var sendSels = [$send];
                for (var s = 0; s < sendSels.length; s++) {
                  var btns = document.querySelectorAll(sendSels[s]);
                  for (var i = btns.length - 1; i >= 0; i--) {
                    var b = btns[i];
                    var r = b.getBoundingClientRect();
                    if (r.width < 8 || r.height < 8) continue;
                    if (b.disabled || b.getAttribute('aria-disabled') === 'true') continue;
                    b.click();
                    return 'click';
                  }
                }
                var compSels = [$composers];
                for (var c = 0; c < compSels.length; c++) {
                  var el = document.querySelector(compSels[c]);
                  if (!el) continue;
                  var cr = el.getBoundingClientRect();
                  if (cr.width < 40 || cr.height < 10) continue;
                  el.focus();
                  var mk = function(t){
                    var ev = new KeyboardEvent(t, {key:'Enter', code:'Enter', bubbles:true, cancelable:true});
                    try {
                      Object.defineProperty(ev, 'keyCode', {get: function(){ return 13; }});
                      Object.defineProperty(ev, 'which', {get: function(){ return 13; }});
                    } catch (e2) {}
                    return ev;
                  };
                  ['keydown','keypress','keyup'].forEach(function(t){
                    el.dispatchEvent(mk(t));
                  });
                  return 'enter';
                }
              } catch (e) {}
              return '';
            })();
        """.trimIndent()
    }

    /** Returns the document readyState ("loading" / "interactive" / "complete"). */
    fun readyStateScript(): String = "(function(){try{return document.readyState||'';}catch(e){return '';}})();"

    /**
     * True once the page's framework (React / Angular / Vue) has hydrated the composer or send
     * button. Clicking a send button before hydration can trigger a native form reload instead
     * of sending, so the relay waits for this before submitting.
     */
    fun hydratedScript(provider: ProviderId): String {
        val selectors = (composerSelectors(provider) + sendButtonSelectors(provider))
            .joinToString(",") { "\"$it\"" }
        return """
            (function(){
              try {
                var sels = [$selectors];
                for (var s = 0; s < sels.length; s++) {
                  var els = document.querySelectorAll(sels[s]);
                  for (var i = 0; i < els.length; i++) {
                    var el = els[i];
                    var r = el.getBoundingClientRect();
                    if (r.width < 10 || r.height < 10) continue;
                    var keys = Object.keys(el);
                    for (var k = 0; k < keys.length; k++) {
                      var key = keys[k];
                      if (key.indexOf('__reactProps') === 0 || key.indexOf('__reactFiber') === 0 ||
                          key.indexOf('__reactEvents') === 0 || key === '__ngContext__' ||
                          key.indexOf('__vue') === 0) return true;
                    }
                  }
                }
              } catch (e) {}
              return false;
            })();
        """.trimIndent()
    }

    /** Clicks a cookie/consent banner button (Reject all / Accept all / Reject non-essential) if present. */
    fun dismissConsentScript(): String = """
        (function(){
          try {
            var wants = ['reject all','reject non-essential','accept all','accept cookies','allow all','i agree','got it'];
            var btns = document.querySelectorAll('button, [role=button]');
            for (var w = 0; w < wants.length; w++) {
              for (var i = 0; i < btns.length; i++) {
                var b = btns[i];
                var t = ((b.innerText || '') + ' ' + (b.getAttribute('aria-label') || '')).trim().toLowerCase();
                var r = b.getBoundingClientRect();
                if (r.width < 20 || r.height < 10) continue;
                if (t === wants[w] || (t.indexOf(wants[w]) >= 0 && t.length < 48)) {
                  b.click();
                  return wants[w];
                }
              }
            }
          } catch (e) {}
          return '';
        })();
    """.trimIndent()

    /** Dispatches an Enter key sequence on the visible composer (alternative submit strategy). */
    fun enterScript(provider: ProviderId): String {
        val composers = composerSelectors(provider).joinToString(",") { "\"$it\"" }
        return """
            (function(){
              try {
                var sels = [$composers];
                for (var c = 0; c < sels.length; c++) {
                  var el = document.querySelector(sels[c]);
                  if (!el) continue;
                  var cr = el.getBoundingClientRect();
                  if (cr.width < 40 || cr.height < 10) continue;
                  el.focus();
                  var mk = function(t){
                    var ev = new KeyboardEvent(t, {key:'Enter', code:'Enter', bubbles:true, cancelable:true});
                    try {
                      Object.defineProperty(ev, 'keyCode', {get: function(){ return 13; }});
                      Object.defineProperty(ev, 'which', {get: function(){ return 13; }});
                    } catch (e2) {}
                    return ev;
                  };
                  ['keydown','keypress','keyup'].forEach(function(t){
                    el.dispatchEvent(mk(t));
                  });
                  return 'enter';
                }
              } catch (e) {}
              return '';
            })();
        """.trimIndent()
    }

    /** True while a visible composer still contains unsent text (used to decide whether to retry submit). */
    fun composerFilledScript(provider: ProviderId): String {
        val composers = composerSelectors(provider).joinToString(",") { "\"$it\"" }
        return """
            (function(){
              try {
                var sels = [$composers];
                for (var s = 0; s < sels.length; s++) {
                  var el = document.querySelector(sels[s]);
                  if (!el) continue;
                  var r = el.getBoundingClientRect();
                  if (r.width < 40 || r.height < 10) continue;
                  var v = (typeof el.value === 'string' ? el.value : (el.innerText || el.textContent || ''));
                  return v.trim().length > 0;
                }
              } catch (e) {}
              return false;
            })();
        """.trimIndent()
    }

    /** Lane error shown when the relay can't find a composer (signed out, consent wall, etc.). */
    fun relaySignInHint(provider: ProviderId): String = when (provider) {
        ProviderId.CHATGPT -> "ChatGPT web wasn't ready. Open Web apps, check the page, then Retry."
        ProviderId.CLAUDE -> "Sign in to Claude in Web apps, then Retry."
        ProviderId.GEMINI -> "Sign in to Gemini in Web apps and accept its prompt, then Retry."
        ProviderId.DEEPSEEK -> "Sign in to DeepSeek in Web apps, then Retry."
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
