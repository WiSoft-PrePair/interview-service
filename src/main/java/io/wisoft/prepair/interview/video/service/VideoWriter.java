package io.wisoft.prepair.interview.video.service;

import io.wisoft.prepair.interview.common.exception.BusinessException;
import io.wisoft.prepair.interview.common.exception.ErrorCode;
import io.wisoft.prepair.interview.video.entity.VideoAnswer;
import io.wisoft.prepair.interview.video.entity.vo.AnswerReview;
import io.wisoft.prepair.interview.video.entity.vo.SessionReport;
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

    public VideoAnswer saveAnswer(UUID sessionId, int seq) {
        VideoSession session = lockSession(sessionId);

        if (session.getSessionStatus() != VideoSessionStatus.IN_PROGRESS) {
            throw new BusinessException(ErrorCode.VIDEO_SESSION_CLOSED);
        }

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

    public void completeAnswer(UUID answerId, AnswerReview review) {
        VideoAnswer answer = answerRepository.findById(answerId)
                .orElseThrow(() -> new BusinessException(ErrorCode.VIDEO_ANSWER_NOT_FOUND));

        answer.complete(review);
    }

    public void closeSession(UUID sessionId) {
        VideoSession session = lockSession(sessionId);

        if (session.getSessionStatus() != VideoSessionStatus.IN_PROGRESS) {
            return;
        }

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

    public void failReport(UUID sessionId) {
        sessionRepository.markReportStatus(
                sessionId, VideoReportStatus.GENERATING, VideoReportStatus.FAILED, Instant.now()
        );
    }

    public void completeReport(UUID sessionId, SessionReport report) {
        VideoSession session = lockSession(sessionId);

        if (session.getReportStatus() != VideoReportStatus.GENERATING) {
            return;
        }

        session.completeReport(report);
    }

    private VideoSession lockSession(UUID sessionId) {
        return sessionRepository.findForUpdate(sessionId)
                .orElseThrow(() -> new BusinessException(ErrorCode.VIDEO_SESSION_NOT_FOUND));
    }
}
