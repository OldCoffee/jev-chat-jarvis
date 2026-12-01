package com.jev.probe.capture

/**
 * Whether two [com.jev.probe.core.ChatSnapshot.signature] values likely belong to
 * the same chat. Empty/unknown is inconclusive. A shared `side:text` token means
 * overlap; disjoint non-empty signatures mean the content changed (e.g. switching
 * contacts while the title bar still shows a skeleton).
 */
internal object ConversationSignatures {
    fun compatible(previous: String?, next: String?): Boolean {
        if (previous.isNullOrEmpty() || next.isNullOrEmpty()) return true
        if (previous == next) return true
        val a = previous.split('|').filter { it.isNotEmpty() }.toSet()
        val b = next.split('|').filter { it.isNotEmpty() }.toSet()
        return a.any { it in b }
    }
}
