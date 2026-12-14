package com.headunit.launcher

/** Nearby searches use several map providers. Keep connection and certificate failures distinct from busy servers. */
internal enum class MapSearchFailure {
    NO_SIGNAL, SECURE_CONNECTION, BUSY, OTHER;

    companion object {
        private val noSignal = listOf("no signal", "unable to resolve", "failed to connect")
        private val secure = listOf("certificate", "ssl", "handshake", "chain validation")
        private val busy = listOf("429", "502", "503", "504", "busy", "timeout", "timed out")

        fun from(message: String?): MapSearchFailure {
            val text = message.orEmpty().lowercase()
            return when {
                noSignal.any(text::contains) -> NO_SIGNAL
                secure.any(text::contains) -> SECURE_CONNECTION
                busy.any(text::contains) -> BUSY
                else -> OTHER
            }
        }
    }
}
