package io.wisoft.prepair.interview.external.gemini.dto;

public record TimedWord(
        String word,
        double start,
        double end
) {
}
