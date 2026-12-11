package io.wisoft.prepair.interview.video.service;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class VideoAnalyzer {

    @Async("videoAnalysisExecutor")
    public void analyzeSession(UUID sessionId) {

    }
}
