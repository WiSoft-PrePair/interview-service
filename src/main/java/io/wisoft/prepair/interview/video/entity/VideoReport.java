package io.wisoft.prepair.interview.video.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.List;

@Embeddable
public record VideoReport(
        @JdbcTypeCode(SqlTypes.JSON)
        @Column(columnDefinition = "JSONB")
        List<Integer> gaze,

        @Column(columnDefinition = "TEXT")
        String gazeComment,

        Integer score,

        @Column(columnDefinition = "TEXT")
        String summary
) {
}
