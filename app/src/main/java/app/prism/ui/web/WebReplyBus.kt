package app.prism.ui.web

import app.prism.core.model.ProviderId
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/** A reply scraped from a provider's embedded web app, ready to merge into the Compare state. */
data class WebReply(
    val provider: ProviderId,
    val prompt: String,
    val text: String,
)

/**
 * Process-wide bridge from [WebAppActivity] to `PrismViewModel` so answers produced in a
 * provider's real web UI show up in Prism's Compare view.
 */
object WebReplyBus {
    private val _replies = MutableSharedFlow<WebReply>(extraBufferCapacity = 16)
    val replies: SharedFlow<WebReply> = _replies.asSharedFlow()

    fun publish(reply: WebReply) {
        _replies.tryEmit(reply)
    }
}
