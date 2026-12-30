package io.wisoft.prepair.interview.external.gemini.dto;

import io.wisoft.prepair.interview.video.entity.vo.PreparedVideo;

public record ReportInput(
        int seq,
        String question,
        String transcript,
        PreparedVideo video
) {
}

