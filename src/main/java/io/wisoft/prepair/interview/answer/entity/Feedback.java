package io.wisoft.prepair.interview.answer.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.List;

@Embeddable
public record Feedback(
        @Column(nullable = false, columnDefinition = "TEXT")
        String summary,

        @JdbcTypeCode(SqlTypes.JSON)
        @Column(nullable = false, columnDefinition = "JSONB")
        List<Highlight> highlights,

        @Column(nullable = false, columnDefinition = "TEXT")
        String guide,

        @JdbcTypeCode(SqlTypes.JSON)
        @Column(nullable = false, columnDefinition = "JSONB")
        List<String> followUps,

        Integer score
) {
}
