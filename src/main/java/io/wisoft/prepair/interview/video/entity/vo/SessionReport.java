package io.wisoft.prepair.interview.video.entity.vo;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.List;

@Embeddable
public record SessionReport(
        Integer score,

        @Column(columnDefinition = "TEXT")
        String summary,

        Integer duration,

        @JdbcTypeCode(SqlTypes.JSON)
        @Column(columnDefinition = "JSONB")
        Pace pace,

        @JdbcTypeCode(SqlTypes.JSON)
        @Column(columnDefinition = "JSONB")
        List<Integer> gaze,

        @JdbcTypeCode(SqlTypes.JSON)
        @Column(columnDefinition = "JSONB")
        List<Filler> fillers
) {
}
