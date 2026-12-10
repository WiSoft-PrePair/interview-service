package io.wisoft.prepair.interview.external.gemini.dto;

import java.util.List;

public record SttTranscript(
        String transcript,
        List<TimedWord> words
) {
}
