package io.wisoft.prepair.interview.external.gemini.dto;

import com.google.genai.gaos.models.interactions.WordInfo;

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

        public static Word from(WordInfo info) {
            return new Word(
                    info.text().orElse(""),
                    toSeconds(info.startOffset().orElseThrow()),
                    toSeconds(info.endOffset().orElseThrow())
            );
        }

        private static double toSeconds(String offset) {
            return Double.parseDouble(offset.replace("s", ""));
        }
    }
}
