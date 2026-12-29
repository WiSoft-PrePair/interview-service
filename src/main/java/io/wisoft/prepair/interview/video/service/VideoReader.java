package io.wisoft.prepair.interview.video.service;

import io.wisoft.prepair.interview.common.exception.BusinessException;
import io.wisoft.prepair.interview.common.exception.ErrorCode;
import io.wisoft.prepair.interview.video.entity.VideoAnswer;
import io.wisoft.prepair.interview.video.entity.VideoQuestion;
import io.wisoft.prepair.interview.video.entity.VideoSession;
import io.wisoft.prepair.interview.video.entity.enums.VideoReportStatus;
import io.wisoft.prepair.interview.video.entity.enums.VideoSessionStatus;
import io.wisoft.prepair.interview.video.repository.VideoAnswerRepository;
import io.wisoft.prepair.interview.video.repository.VideoQuestionRepository;
import io.wisoft.prepair.interview.video.repository.VideoSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class VideoReader {

    private final VideoQuestionRepository questionRepository;
    private final VideoSessionRepository sessionRepository;
    private final VideoAnswerRepository answerRepository;

    /** 질문
     * 1. getQuestions : 세트에 포함된 질문 목록 조회
     * 2. getQuestion : 세트와 순번으로 질문 조회
     * 3. getFirstQuestions : 세트별 첫 질문 조회
     */
    public List<VideoQuestion> getQuestions(int setNo) {
        List<VideoQuestion> questions = questionRepository.findBySetNo(setNo);

        if (questions.isEmpty()) {
            throw new BusinessException(ErrorCode.VIDEO_SET_NOT_FOUND);
        }

        return questions;
    }

    public VideoQuestion getQuestion(int setNo, int seq) {
        return questionRepository.findBySetNoAndSeq(setNo, seq)
                .orElseThrow(() -> new BusinessException(ErrorCode.VIDEO_QUESTION_NOT_FOUND));
    }

    public List<VideoQuestion> getFirstQuestions() {
        return questionRepository.findFirstInSets();
    }

    /** 면접 세션
     * 1. countSessionsByDate : 회원이 해당 날짜에 배정받은 세션 수 조회
     * 2. getSessions : 회원의 면접 이력 조회
     * 3. validateActiveSession : 세션 소유권과 진행 상태 검증
     * 4. getExpiredSessions : 기준 시각 전에 시작해 아직 진행 중인 세션 조회
     */
    public int countSessionsByDate(UUID memberId, LocalDate date) {
        return sessionRepository.countByDate(memberId, date);
    }

    public Slice<VideoSession> getSessions(UUID memberId, Integer setNo, Instant cursor, Pageable pageable) {
        return sessionRepository.findCompletedSessions(memberId, setNo, cursor, pageable);
    }

    public void validateActiveSession(UUID memberId, UUID sessionId) {
        VideoSession session = getOwnedSession(memberId, sessionId);

        if (session.getSessionStatus() != VideoSessionStatus.IN_PROGRESS) {
            throw new BusinessException(ErrorCode.VIDEO_SESSION_CLOSED);
        }
    }

    public List<VideoSession> getExpiredSessions(Instant cutoff) {
        return sessionRepository.findExpiredSessions(cutoff);
    }

    /** 답변
     * 1. getAnswer : 세션 정보와 함께 답변 조회
     * 2. getReviewedAnswers : 평가가 완료된 답변을 질문 순서대로 조회
     * 3. getSubmittedAnswers : 제출된 전체 답변을 질문 순서대로 조회
     */
    public VideoAnswer getAnswer(UUID answerId) {
        return answerRepository.findWithSession(answerId)
                .orElseThrow(() -> new BusinessException(ErrorCode.VIDEO_ANSWER_NOT_FOUND));
    }

    public List<VideoAnswer> getReviewedAnswers(UUID sessionId) {
        List<VideoAnswer> answers = answerRepository.findReviewedAnswers(sessionId);

        if (answers.isEmpty()) {
            throw new BusinessException(ErrorCode.VIDEO_ANSWER_NOT_FOUND);
        }

        return answers;
    }

    public List<VideoAnswer> getSubmittedAnswers(UUID sessionId) {
        return answerRepository.findAllByVideoSessionIdOrderBySeqAsc(sessionId);
    }

    /** 리포트
     * 1. getReportTargetIds : 리포트 생성 대상 세션 ID 조회
     * 2. getReportReadySession : 회원의 면접 세션 조회 및 리포트 생성 완료 여부 검증
     */
    public List<UUID> getReportTargetIds() {
        return sessionRepository.findReportTargetIds();
    }

    public VideoSession getReportReadySession(UUID memberId, UUID sessionId) {
        VideoSession session = getOwnedSession(memberId, sessionId);

        if (session.getReportStatus() != VideoReportStatus.DONE) {
            throw new BusinessException(ErrorCode.VIDEO_REPORT_NOT_READY);
        }

        return session;
    }

    /** 공통 조회
     * 1. getOwnedSession : 회원 소유의 세션 조회
     */
    private VideoSession getOwnedSession(UUID memberId, UUID sessionId) {
        return sessionRepository.findOwned(memberId, sessionId)
                .orElseThrow(() -> new BusinessException(ErrorCode.VIDEO_SESSION_NOT_FOUND));
    }
}
