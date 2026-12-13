package io.wisoft.prepair.interview.video.entity.vo;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.List;

@Embeddable
public record AnswerReview(
        @Column(columnDefinition = "TEXT")
        String transcript,

        @JdbcTypeCode(SqlTypes.JSON)
        @Column(columnDefinition = "JSONB")
        List<AnswerWord> words,

        @JdbcTypeCode(SqlTypes.JSON)
        @Column(columnDefinition = "JSONB")
        List<Integer> fillerIndexes,

        @Column(columnDefinition = "TEXT")
        String guide,

        @Column(columnDefinition = "TEXT")
        String improvedAnswer
) {
}
