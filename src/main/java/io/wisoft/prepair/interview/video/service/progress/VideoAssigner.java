package io.wisoft.prepair.interview.video.service.progress;

import io.wisoft.prepair.interview.video.service.VideoReader;
import io.wisoft.prepair.interview.video.service.VideoWriter;
import io.wisoft.prepair.interview.common.exception.BusinessException;
import io.wisoft.prepair.interview.common.exception.ErrorCode;
import io.wisoft.prepair.interview.video.dto.response.VideoAssignResponse;
import io.wisoft.prepair.interview.video.dto.response.VideoAssignResponse.AssignedQuestion;
import io.wisoft.prepair.interview.video.entity.VideoQuestion;
import io.wisoft.prepair.interview.video.entity.VideoSession;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class VideoAssigner {

    public static final int DAILY_LIMIT = 3;

    private final VideoReader videoReader;
    private final VideoWriter videoWriter;

    @Value("${aws.cloudfront.url}")
    private String cloudfrontUrl;

    public VideoAssignResponse assignQuestion(UUID memberId, int setNo) {
        LocalDate today = LocalDate.now();

        // 01. 한도 확인 | 오늘 시작한 면접 수로 하루 한도 검사
        int todayCount = checkLimit(memberId, today);

        // 02. 질문 조회 | 세트의 질문을 순서대로 조회
        List<VideoQuestion> questions = videoReader.getQuestions(setNo);

        // 03. 세션 저장 | 세트 번호·오늘 순번과 함께 저장
        VideoSession session = videoWriter.saveSession(memberId, setNo, todayCount + 1, today);

        // 04. 응답 | 질문마다 음성 주소를 담아 반환
        List<AssignedQuestion> result = questions.stream()
                .map(question -> AssignedQuestion.of(question, audioUrl(question)))
                .toList();

        return VideoAssignResponse.of(session, result);
    }

    private int checkLimit(UUID memberId, LocalDate today) {
        int todayCount = videoReader.countSessionsByDate(memberId, today);

        if (todayCount >= DAILY_LIMIT) {
            throw new BusinessException(ErrorCode.VIDEO_DAILY_LIMIT_EXCEEDED);
        }

        return todayCount;
    }

    private String audioUrl(VideoQuestion question) {
        return cloudfrontUrl + "/tts/" + question.getSetNo() + "-" + question.getSeq() + ".mp3";
    }
}
