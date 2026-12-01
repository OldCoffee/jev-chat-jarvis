package com.jev.probe.capture

import com.jev.probe.core.Msg

/**
 * Decides whether a chat screen brings anything new. Scrolling through history
 * changes which messages are on screen without anything new arriving, so it must
 * neither re-analyze nor clear the card.
 *
 * A message counts as new only when the current window extends the previously
 * observed bottom window with a non-empty suffix after an overlap (arriving at
 * the bottom). A fling into old history shares no suffix/prefix overlap with the
 * remembered bottom, so it is not new either.
 *
 * Keys are side + text only for overlap matching. Ordered-window comparison means
 * a repeated identical short phrase at the bottom ("在吗" again) still counts as
 * new — a set-of-keys gate used to miss those. Call [reset] whenever the
 * conversation changes.
 */
internal class NewMessageGate {

    enum class Verdict { FIRST_LOOK, NEW_FROM_OTHER, NEW_FROM_ME, NOTHING_NEW }

    /** Last window that was treated as the chat bottom (not a scroll-up view). */
    private var bottomKeys: List<String> = emptyList()

    fun reset() {
        bottomKeys = emptyList()
    }

    fun observe(messages: List<Msg>): Verdict {
        if (messages.isEmpty()) return Verdict.NOTHING_NEW
        val keys = messages.map { key(it) }
        if (bottomKeys.isEmpty()) {
            bottomKeys = keys
            return Verdict.FIRST_LOOK
        }
        // Longest k where the last k of the remembered bottom equals the first k
        // of this window: that is a scroll-down / stay-at-bottom overlap.
        var overlap = minOf(bottomKeys.size, keys.size)
        while (overlap > 0 && bottomKeys.takeLast(overlap) != keys.take(overlap)) overlap--

        if (overlap == 0) {
            // No shared edge with the remembered bottom → scrolled/flung into
            // history. Keep bottomKeys so returning to the bottom still matches.
            return Verdict.NOTHING_NEW
        }
        if (overlap == keys.size) {
            // This window is a prefix of (or equal to) the remembered bottom —
            // same place or fewer rows visible, nothing arrived below.
            return Verdict.NOTHING_NEW
        }
        // Non-empty suffix below the overlap: something new at the bottom.
        bottomKeys = keys
        return if (messages.last().side == "other") Verdict.NEW_FROM_OTHER
        else Verdict.NEW_FROM_ME
    }

    private fun key(m: Msg) = m.side + "\u0000" + m.text
}
