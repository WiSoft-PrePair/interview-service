package io.wisoft.prepair.interview.video.service;

import io.wisoft.prepair.interview.common.exception.BusinessException;
import io.wisoft.prepair.interview.common.exception.ErrorCode;
import io.wisoft.prepair.interview.video.entity.VideoAnswer;
import io.wisoft.prepair.interview.video.entity.VideoQuestion;
import io.wisoft.prepair.interview.video.entity.VideoSession;
import io.wisoft.prepair.interview.video.repository.VideoAnswerRepository;
import io.wisoft.prepair.interview.video.repository.VideoQuestionRepository;
import io.wisoft.prepair.interview.video.repository.VideoSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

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
                .orElseThrow(() -> new BusinessException(ErrorCode.SESSION_NOT_FOUND));
    }

    public VideoAnswer getAnswer(UUID answerId) {
        return answerRepository.findWithSession(answerId)
                .orElseThrow(() -> new BusinessException(ErrorCode.VIDEO_ANSWER_NOT_FOUND));
    }

    public VideoQuestion getQuestion(int setNo, int seq) {
        return questionRepository.findInSet(setNo, seq)
                .orElseThrow(() -> new BusinessException(ErrorCode.VIDEO_QUESTION_NOT_FOUND));
    }
}
