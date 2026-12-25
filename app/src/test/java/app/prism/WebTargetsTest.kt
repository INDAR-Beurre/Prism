package app.prism

import app.prism.core.features.WebReplyMerge
import app.prism.core.model.ProviderId
import app.prism.ui.web.WebTargets
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WebTargetsTest {

    @Test fun `home urls point at each providers web app`() {
        assertEquals("https://chatgpt.com/", WebTargets.homeUrl(ProviderId.CHATGPT))
        assertEquals("https://claude.ai/new", WebTargets.homeUrl(ProviderId.CLAUDE))
        assertEquals("https://gemini.google.com/app", WebTargets.homeUrl(ProviderId.GEMINI))
        assertEquals("https://chat.deepseek.com/", WebTargets.homeUrl(ProviderId.DEEPSEEK))
        assertEquals("chat.deepseek.com", WebTargets.host(ProviderId.DEEPSEEK))
    }

    @Test fun `mobile user agent hides webview markers`() {
        val ua = WebTargets.userAgent(desktop = false)
        assertFalse("wv marker must be stripped", ua.contains("; wv"))
        assertFalse(ua.contains("Version/4.0"))
        assertTrue(ua.contains("Chrome/"))
        assertTrue(ua.contains("Mobile"))
        assertTrue(ua.startsWith("Mozilla/5.0"))
    }

    @Test fun `desktop user agent is a desktop chrome identity`() {
        val ua = WebTargets.userAgent(desktop = true)
        assertTrue(ua.contains("X11"))
        assertFalse(ua.contains("Mobile"))
        assertTrue(ua.contains("Chrome/"))
    }

    @Test fun `prefill script embeds a safely escaped prompt literal`() {
        val prompt = "Line1\n\"quoted\" \\ slash $ dollar `tick`"
        val js = WebTargets.prefillScript(ProviderId.CHATGPT, prompt)
        assertTrue(js.contains(WebTargets.jsString(prompt)))
        assertTrue(js.contains("#prompt-textarea"))
        assertFalse("raw newline must not appear inside the JS string literal", js.contains("Line1\n\"quoted\""))
        assertTrue(js.contains("\\n"))
        assertTrue(js.contains("\\\"quoted\\\""))
    }

    @Test fun `jsString handles control characters and line separators`() {
        val s = WebTargets.jsString("a\u0007b\u2028c\u2029d")
        assertEquals("\"a\\u0007b\\u2028c\\u2029d\"", s)
        assertEquals("\"\\\"\"", WebTargets.jsString("\""))
        assertEquals("\"\\\\\"", WebTargets.jsString("\\"))
    }

    @Test fun `prefill stays scoped to the providers own host`() {
        assertTrue(WebTargets.isProviderHost(ProviderId.CHATGPT, "https://chatgpt.com/c/abc"))
        assertFalse(WebTargets.isProviderHost(ProviderId.CHATGPT, "https://accounts.google.com/signin"))
        assertFalse(WebTargets.isProviderHost(ProviderId.CLAUDE, "http://claude.ai/new"))
        assertTrue(WebTargets.isProviderHost(ProviderId.GEMINI, "https://gemini.google.com/app/xyz"))
        assertFalse(WebTargets.isProviderHost(ProviderId.GEMINI, null))
    }

    @Test fun `composer selectors exist for every provider`() {
        ProviderId.entries.forEach { p ->
            assertTrue("selectors for $p", WebTargets.composerSelectors(p).isNotEmpty())
            assertTrue(WebTargets.jsString("x").startsWith("\""))
        }
    }

    @Test fun `chatgpt selectors cover the mobile composer`() {
        val selectors = WebTargets.composerSelectors(ProviderId.CHATGPT)
        assertTrue("desktop composer", selectors.contains("#prompt-textarea"))
        assertTrue("mobile composer", selectors.contains("#mobile-composer-prompt"))
    }

    @Test fun `reply scripts exist for every provider and target assistant messages`() {
        val gpt = WebTargets.replyScript(ProviderId.CHATGPT)
        assertTrue(gpt.contains("data-message-role=assistant"))
        val claude = WebTargets.replyScript(ProviderId.CLAUDE)
        assertTrue(claude.contains("assistant-message"))
        val gemini = WebTargets.replyScript(ProviderId.GEMINI)
        assertTrue(gemini.contains("model-response"))
        val userGpt = WebTargets.userPromptScript(ProviderId.CHATGPT)
        assertTrue(userGpt.contains("data-message-role=user"))
        ProviderId.entries.forEach { p ->
            assertTrue(WebTargets.replyScript(p).contains("querySelectorAll"))
            assertTrue(WebTargets.userPromptScript(p).contains("querySelectorAll"))
        }
    }

    @Test fun `web reply merge matches same prompt and rejects a different question`() {
        assertTrue(WebReplyMerge.shouldMergeIntoCurrent("", "What is 2+2?"))
        assertTrue(WebReplyMerge.shouldMergeIntoCurrent("What is 2+2?", "what is 2+2?"))
        assertTrue(WebReplyMerge.shouldMergeIntoCurrent("Explain Rust ownership in depth", "Explain Rust ownership in depth please"))
        assertTrue(WebReplyMerge.shouldMergeIntoCurrent("Explain Rust ownership in depth", ""))
        assertFalse(WebReplyMerge.shouldMergeIntoCurrent("What is 2+2?", "Write a poem about the sea"))
        assertFalse(WebReplyMerge.shouldMergeIntoCurrent("Rust vs Go", "Rust"))
    }

    @Test fun `native stream is not overwritten by a shorter web scrape while active`() {
        assertTrue(WebReplyMerge.shouldKeepNativeLane(nativeActive = true, nativeLength = 500, webLength = 20))
        assertFalse(WebReplyMerge.shouldKeepNativeLane(nativeActive = true, nativeLength = 20, webLength = 500))
        assertFalse(WebReplyMerge.shouldKeepNativeLane(nativeActive = false, nativeLength = 500, webLength = 20))
    }

    @Test fun `deepseek selectors and submit script exist`() {
        assertTrue(WebTargets.composerSelectors(ProviderId.DEEPSEEK).contains("#chat-input"))
        assertTrue(WebTargets.replyScript(ProviderId.DEEPSEEK).contains("ds-markdown"))
        assertTrue(WebTargets.submitScript(ProviderId.DEEPSEEK).contains("keydown"))
        assertTrue(WebTargets.sendButtonSelectors(ProviderId.DEEPSEEK).isNotEmpty())
        ProviderId.entries.forEach { p ->
            assertTrue(WebTargets.submitScript(p).contains("b.click()"))
            assertTrue(WebTargets.relaySignInHint(p).isNotBlank())
        }
    }

    @Test fun `relay helpers cover hydration consent and submit fallbacks`() {
        ProviderId.entries.forEach { p ->
            val hydrated = WebTargets.hydratedScript(p)
            assertTrue(hydrated.contains("__reactProps"))
            assertTrue(hydrated.contains("__ngContext__"))
            assertTrue(WebTargets.readyStateScript().contains("document.readyState"))
            assertTrue(WebTargets.dismissConsentScript().contains("reject all"))
            assertTrue(WebTargets.enterScript(p).contains("keyCode"))
            assertTrue(WebTargets.composerFilledScript(p).contains("querySelector"))
        }
    }
}
