package io.wisoft.prepair.interview.external.gemini.dto;


public record VideoAnalysisInput(
        String question,
        String transcript,
        String guide,
        GeminiFile video
) {
}

