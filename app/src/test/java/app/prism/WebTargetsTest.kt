package app.prism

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
}
