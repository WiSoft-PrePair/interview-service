package io.wisoft.prepair.interview.external.openai.dto;

public record ReportInput(
        int seq,
        String question,
        String transcript
) {
}
