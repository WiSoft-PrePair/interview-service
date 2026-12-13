package io.wisoft.prepair.interview.video.service;

import io.wisoft.prepair.interview.video.service.progress.VideoAssigner;
import io.wisoft.prepair.interview.video.dto.response.VideoQuota;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class VideoService {

    private final VideoReader videoReader;

    public VideoQuota getQuota(UUID memberId) {
        int used = videoReader.countToday(memberId, LocalDate.now());
        return VideoQuota.of(used, VideoAssigner.DAILY_LIMIT, VideoAssigner.DAILY_LIMIT - used);
    }
}
