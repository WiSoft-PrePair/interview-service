package io.wisoft.prepair.interview.video.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.List;

@Embeddable
public record VideoFeedback(
        @Column(columnDefinition = "TEXT")
        String transcript,

        @Column(columnDefinition = "TEXT")
        String improvedAnswer,

        @JdbcTypeCode(SqlTypes.JSON)
        @Column(columnDefinition = "JSONB")
        List<Integer> gaze,

        @JdbcTypeCode(SqlTypes.JSON)
        @Column(columnDefinition = "JSONB")
        List<VideoHabit> habits
) {
}
