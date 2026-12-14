package io.wisoft.prepair.interview.external.openai.support;

import io.wisoft.prepair.interview.answer.entity.Feedback;
import io.wisoft.prepair.interview.common.exception.BusinessException;
import io.wisoft.prepair.interview.common.exception.ErrorCode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.*;

class FeedbackScoreTest {

    private final FeedbackParser parser = new FeedbackParser();
    private final FeedbackConverter converter = new FeedbackConverter(parser);

    @ParameterizedTest
    @ValueSource(ints = {1, 75, 100})
    void preservesValidScoreInFeedback(int score) {
        Feedback feedback = converter.convert("답변", json(", \"score\": " + score));

        assertEquals(score, feedback.score());
    }

    @ParameterizedTest
    @ValueSource(strings = {", \"score\": 0", ", \"score\": -1", ", \"score\": 101", ", \"score\": null", ""})
    void rejectsInvalidOrMissingScore(String scoreField) {
        BusinessException exception = assertThrows(BusinessException.class,
                () -> parser.parse(json(scoreField)));

        assertEquals(ErrorCode.OPENAI_INVALID_RESPONSE, exception.getErrorCode());
    }

    @Test
    void serializesLegacyFeedbackWithoutScore() {
        JsonMapper mapper = JsonMapper.builder().build();
        Feedback feedback = mapper.readValue(json(""), Feedback.class);

        assertNull(feedback.score());
        assertTrue(mapper.readTree(mapper.writeValueAsString(feedback)).get("score").isNull());
    }

    private String json(String scoreField) {
        return """
                {"summary": "총평", "comments": [], "highlights": [],
                 "guide": "개선 방향", "followUps": []%s}
                """.formatted(scoreField);
    }
}
