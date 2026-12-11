package io.wisoft.prepair.interview.video.service;

import io.wisoft.prepair.interview.common.exception.BusinessException;
import io.wisoft.prepair.interview.common.exception.ErrorCode;
import io.wisoft.prepair.interview.video.entity.VideoAnswer;
import io.wisoft.prepair.interview.video.entity.VideoFeedback;
import io.wisoft.prepair.interview.video.entity.VideoSession;
import io.wisoft.prepair.interview.video.entity.enums.VideoAnswerStatus;
import io.wisoft.prepair.interview.video.entity.enums.VideoReportStatus;
import io.wisoft.prepair.interview.video.entity.enums.VideoSessionStatus;
import io.wisoft.prepair.interview.video.repository.VideoAnswerRepository;
import io.wisoft.prepair.interview.video.repository.VideoSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Component
@Transactional
@RequiredArgsConstructor
public class VideoWriter {

    private final VideoSessionRepository sessionRepository;
    private final VideoAnswerRepository answerRepository;

    public VideoSession saveSession(UUID memberId, int setNo, int dailySeq, LocalDate assignedDate) {
        try {
            return sessionRepository.saveAndFlush(
                    new VideoSession(memberId, setNo, dailySeq, assignedDate)
            );
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException(ErrorCode.VIDEO_ASSIGN_CONFLICT, e);
        }
    }

    public VideoAnswer saveAnswer(VideoSession session, int seq) {
        try {
            return answerRepository.saveAndFlush(
                    new VideoAnswer(session, seq)
            );
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException(ErrorCode.VIDEO_ANSWER_DUPLICATED, e);
        }
    }

    public void failAnswer(UUID answerId) {
        answerRepository.markStatus(answerId, VideoAnswerStatus.FAILED, Instant.now());
    }

    public void completeAnswer(UUID answerId, VideoFeedback feedback) {
        VideoAnswer answer = answerRepository.findById(answerId)
                .orElseThrow(() -> new BusinessException(ErrorCode.VIDEO_ANSWER_NOT_FOUND));

        answer.complete(feedback);
    }

    public void closeSession(UUID sessionId) {
        VideoReportStatus reportStatus = answerRepository.countInSession(sessionId) > 0
                ? VideoReportStatus.PENDING
                : VideoReportStatus.NONE;

        sessionRepository.markStatus(
                sessionId, VideoSessionStatus.DONE, reportStatus, Instant.now()
        );
    }

    public boolean startReport(UUID sessionId) {
        return sessionRepository.markReportStatus(
                sessionId, VideoReportStatus.PENDING, VideoReportStatus.GENERATING, Instant.now()
        ) == 1;
    }
}
