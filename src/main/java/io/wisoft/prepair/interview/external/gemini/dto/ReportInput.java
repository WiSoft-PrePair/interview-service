package io.wisoft.prepair.interview.external.gemini.dto;


public record ReportInput(
        String question,
        String transcript,
        GeminiFile video
) {
}

