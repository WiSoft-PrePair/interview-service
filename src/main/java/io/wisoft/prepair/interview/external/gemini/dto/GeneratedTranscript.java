package io.wisoft.prepair.interview.external.gemini.dto;

import java.util.List;

public record GeneratedTranscript(
        String transcript,
        List<Word> words
) {

    public record Word(
            String word,
            double start,
            double end
    ) {
    }
}
