package io.wisoft.prepair.interview.video.service;

import io.wisoft.prepair.interview.common.exception.BusinessException;
import io.wisoft.prepair.interview.common.exception.ErrorCode;
import io.wisoft.prepair.interview.common.outbox.entity.OutboxType;
import io.wisoft.prepair.interview.common.outbox.OutboxWriter;
import io.wisoft.prepair.interview.video.entity.VideoAnswer;
import io.wisoft.prepair.interview.video.entity.enums.VideoAnswerStatus;
import io.wisoft.prepair.interview.video.entity.vo.AnswerReview;
import io.wisoft.prepair.interview.video.entity.vo.SessionReport;
import io.wisoft.prepair.interview.video.entity.VideoSession;
import io.wisoft.prepair.interview.video.entity.enums.VideoReportStatus;
import io.wisoft.prepair.interview.video.entity.enums.VideoSessionStatus;
import io.wisoft.prepair.interview.video.repository.VideoAnswerRepository;
import io.wisoft.prepair.interview.video.repository.VideoSessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Slf4j
@Component
@Transactional
@RequiredArgsConstructor
public class VideoWriter {

    private final VideoSessionRepository sessionRepository;
    private final VideoAnswerRepository answerRepository;
    private final OutboxWriter outboxWriter;

    /**
     * 답변
     * 1. saveAnswer : 진행 중인 면접에 답변을 평가 대기 상태로 저장
     * 2. failAnswer : 평가 대기(PENDING)인 답변만 FAILED로 변경하고 변경 여부 반환
     * 3. completeAnswer : 평가 대기(PENDING)인 답변만 결과를 저장하고 DONE으로 변경
     */
    public VideoAnswer saveAnswer(UUID sessionId, int seq) {
        VideoSession session = lockSession(sessionId);

        if (session.getSessionStatus() != VideoSessionStatus.IN_PROGRESS) {
            throw new BusinessException(ErrorCode.VIDEO_SESSION_CLOSED);
        }

        VideoAnswer answer;
        try {
            answer = answerRepository.saveAndFlush(
                    new VideoAnswer(session, seq)
            );
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException(ErrorCode.VIDEO_ANSWER_DUPLICATED, e);
        }

        outboxWriter.append(OutboxType.ANSWER_REVIEW, answer.getId());
        return answer;
    }

    public boolean failAnswer(UUID answerId) {
        return answerRepository.markFailed(answerId, Instant.now()) > 0;
    }

    public void completeAnswer(UUID answerId, AnswerReview review) {
        VideoAnswer answer = answerRepository.findForUpdate(answerId)
                .orElseThrow(() -> new BusinessException(ErrorCode.VIDEO_ANSWER_NOT_FOUND));

        if (answer.getStatus() != VideoAnswerStatus.PENDING) {
            return;
        }

        answer.complete(review);
    }

    /**
     * 면접 세션
     * 1. saveSession : 배정된 질문 세트로 면접 세션 생성
     * 2. closeSession : 진행 중인 면접을 종료하고 답변이 있으면 리포트를 PENDING으로 변경
     */
    public VideoSession saveSession(UUID memberId, int setNo, int dailySeq, LocalDate assignedDate) {
        try {
            return sessionRepository.saveAndFlush(
                    new VideoSession(memberId, setNo, dailySeq, assignedDate)
            );
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException(ErrorCode.VIDEO_ASSIGN_CONFLICT, e);
        }
    }

    public VideoSession closeSession(UUID memberId, UUID sessionId) {
        VideoSession session = lockOwnedSession(memberId, sessionId);

        if (session.getSessionStatus() != VideoSessionStatus.IN_PROGRESS) {
            return session;
        }

        boolean hasAnswer = answerRepository.existsByVideoSessionId(sessionId);
        session.close(hasAnswer);

        return session;
    }

    /**
     * 리포트
     * 1. startReport : 평가 완료 답변이 있으면 생성 작업을 등록하고 없으면 FAILED로 변경
     * 2. completeReport : 생성 중인 리포트의 결과를 저장하고 DONE으로 변경
     * 3. failReport : 생성 중인 리포트를 FAILED로 변경하고 변경 여부 반환
     */
    public void startReport(UUID sessionId) {
        boolean hasReviewedAnswer = answerRepository
                .existsByVideoSessionIdAndStatus(sessionId, VideoAnswerStatus.DONE);

        if (!hasReviewedAnswer) {
            int failed = sessionRepository.markReportStatus(
                    sessionId, VideoReportStatus.PENDING, VideoReportStatus.FAILED, Instant.now()
            );

            if (failed > 0) {
                log.atError()
                        .addKeyValue("sessionId", sessionId)
                        .log("[화상 면접] 리포트 생성 최종 실패 | 분석된 답변 없음");
            }
            return;
        }

        int updated = sessionRepository.markReportStatus(
                sessionId, VideoReportStatus.PENDING, VideoReportStatus.GENERATING, Instant.now()
        );

        if (updated == 0) {
            return;
        }

        outboxWriter.append(OutboxType.SESSION_REPORT, sessionId);
    }

    public void completeReport(UUID sessionId, SessionReport report) {
        VideoSession session = lockSession(sessionId);

        if (session.getReportStatus() != VideoReportStatus.GENERATING) {
            return;
        }

        session.completeReport(report);
    }

    public boolean failReport(UUID sessionId) {
        return sessionRepository.markReportStatus(
                sessionId, VideoReportStatus.GENERATING, VideoReportStatus.FAILED, Instant.now()
        ) > 0;
    }

    /**
     * 세션 잠금
     * 1. lockSession : 세션을 조회하고 비관적 쓰기 락 획득
     * 2. lockOwnedSession : 회원 소유의 세션만 조회하고 비관적 쓰기 락 획득
     */
    private VideoSession lockSession(UUID sessionId) {
        return sessionRepository.findForUpdate(sessionId)
                .orElseThrow(() -> new BusinessException(ErrorCode.VIDEO_SESSION_NOT_FOUND));
    }

    private VideoSession lockOwnedSession(UUID memberId, UUID sessionId) {
        return sessionRepository.findOwnedForUpdate(memberId, sessionId)
                .orElseThrow(() -> new BusinessException(ErrorCode.VIDEO_SESSION_NOT_FOUND));
    }
}
