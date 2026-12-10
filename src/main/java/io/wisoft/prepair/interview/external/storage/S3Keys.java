package io.wisoft.prepair.interview.external.storage;

import java.util.UUID;

public final class S3Keys {

    private S3Keys() {
    }

    public static String answerAudio(UUID sessionId, int seq) {
        return "interview-audio/" + sessionId + "/" + seq;
    }

    public static String answerVideo(UUID sessionId, int seq) {
        return "interview-video/" + sessionId + "/" + seq;
    }
}
