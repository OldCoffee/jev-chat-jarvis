package com.jev.probe.jev

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class JevQuestionsRankTest {

    @Test fun rankQuestionAcceptsTwoCandidates() {
        val q = JevQuestions.rankQuestion(listOf("稳妥承接", "给个承诺"))
        val criteria = q.getJSONObject("best_reply").getJSONObject("criteria")
        assertEquals("稳妥承接", criteria.getString("reply_a"))
        assertEquals("给个承诺", criteria.getString("reply_b"))
        assertFalse(criteria.has("reply_c"))
    }

    @Test fun rankQuestionAcceptsThreeCandidates() {
        val q = JevQuestions.rankQuestion(listOf("a", "b", "c"))
        val criteria = q.getJSONObject("best_reply").getJSONObject("criteria")
        assertTrue(criteria.has("reply_a"))
        assertTrue(criteria.has("reply_b"))
        assertTrue(criteria.has("reply_c"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rankQuestionRejectsSingleCandidate() {
        JevQuestions.rankQuestion(listOf("only"))
    }
}
