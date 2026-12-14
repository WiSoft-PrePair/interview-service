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

    public int countToday(UUID memberId, LocalDate today) {
        return sessionRepository.countToday(memberId, today);
    }

    public List<VideoQuestion> getQuestions(int setNo) {
        List<VideoQuestion> questions = questionRepository.findSet(setNo);

        if (questions.isEmpty()) {
            throw new BusinessException(ErrorCode.VIDEO_SET_NOT_FOUND);
        }

        return questions;
    }

    public VideoSession getSession(UUID sessionId, UUID memberId) {
        return sessionRepository.findOwned(sessionId, memberId)
                .orElseThrow(() -> new BusinessException(ErrorCode.VIDEO_SESSION_NOT_FOUND));
    }

    public Slice<VideoSession> getSessions(UUID memberId, Integer setNo, Instant cursor, Pageable pageable) {
        return sessionRepository.findHistory(memberId, setNo, cursor, pageable);
    }

    public VideoSession getActiveSession(UUID sessionId, UUID memberId) {
        VideoSession session = getSession(sessionId, memberId);

        if (session.getSessionStatus() != VideoSessionStatus.IN_PROGRESS) {
            throw new BusinessException(ErrorCode.VIDEO_SESSION_CLOSED);
        }

        return session;
    }

    public VideoSession getDoneReportSession(UUID sessionId, UUID memberId) {
        VideoSession session = getSession(sessionId, memberId);

        if (session.getReportStatus() != VideoReportStatus.DONE) {
            throw new BusinessException(ErrorCode.VIDEO_REPORT_NOT_READY);
        }

        return session;
    }

    public VideoAnswer getAnswer(UUID answerId) {
        return answerRepository.findWithSession(answerId)
                .orElseThrow(() -> new BusinessException(ErrorCode.VIDEO_ANSWER_NOT_FOUND));
    }

    public List<VideoQuestion> getFirstQuestions() {
        return questionRepository.findFirstInSets();
    }

    public VideoQuestion getQuestion(int setNo, int seq) {
        return questionRepository.findInSet(setNo, seq)
                .orElseThrow(() -> new BusinessException(ErrorCode.VIDEO_QUESTION_NOT_FOUND));
    }

    public List<UUID> getReportTargetIds() {
        return sessionRepository.getReportTargetIds();
    }

    public List<VideoAnswer> getDoneAnswers(UUID sessionId) {
        List<VideoAnswer> answers = answerRepository.findDone(sessionId);

        if (answers.isEmpty()) {
            throw new BusinessException(ErrorCode.VIDEO_ANSWER_NOT_FOUND);
        }

        return answers;
    }
}
