package com.jev.probe.capture

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ConversationSignaturesTest {

    @Test fun emptyIsInconclusive() {
        assertTrue(ConversationSignatures.compatible(null, "other:hi"))
        assertTrue(ConversationSignatures.compatible("other:hi", null))
        assertTrue(ConversationSignatures.compatible("", "other:hi"))
    }

    @Test fun identicalMatches() {
        assertTrue(ConversationSignatures.compatible("other:a|me:b", "other:a|me:b"))
    }

    @Test fun overlappingTokensMatch() {
        assertTrue(ConversationSignatures.compatible("other:a|me:b|other:c", "me:b|other:c|me:d"))
    }

    @Test fun disjointMeansDifferentChat() {
        assertFalse(ConversationSignatures.compatible("other:alice1|me:alice2", "other:bob1|me:bob2"))
    }
}
