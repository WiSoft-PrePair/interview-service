package io.wisoft.prepair.interview.video.service;

import io.wisoft.prepair.interview.video.service.progress.VideoAssigner;
import io.wisoft.prepair.interview.video.dto.response.ReviewedAnswer;
import io.wisoft.prepair.interview.video.dto.response.VideoQuota;
import io.wisoft.prepair.interview.video.dto.response.VideoReportResponse;
import io.wisoft.prepair.interview.video.entity.VideoAnswer;
import io.wisoft.prepair.interview.video.entity.VideoQuestion;
import io.wisoft.prepair.interview.video.entity.VideoSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class VideoService {

    private final VideoReader videoReader;

    public VideoQuota getQuota(UUID memberId) {
        int used = videoReader.countToday(memberId, LocalDate.now());
        return VideoQuota.of(used, VideoAssigner.DAILY_LIMIT, VideoAssigner.DAILY_LIMIT - used);
    }

    public VideoReportResponse getReport(UUID memberId, UUID sessionId) {
        // 01. 세션 확인 | 남의 면접이거나 리포트가 완성(DONE)되지 않았으면 조회 불가
        VideoSession session = videoReader.getDoneReportSession(sessionId, memberId);

        // 02. 답변·질문 조회 | 리뷰가 끝난(DONE) 답변과 세트 질문
        List<VideoAnswer> answers = videoReader.getDoneAnswers(sessionId);
        List<VideoQuestion> questions = videoReader.getQuestions(session.getSetNo());

        // 03. 답변 조립 | 답변 번호로 질문 문장을 찾아 붙임
        Map<Integer, String> questionBySeq = questions.stream()
                .collect(Collectors.toMap(VideoQuestion::getSeq, VideoQuestion::getQuestion));

        List<ReviewedAnswer> reviewedAnswers = answers.stream()
                .map(answer -> ReviewedAnswer.of(answer, questionBySeq.get(answer.getSeq())))
                .toList();

        return VideoReportResponse.of(session.getReport(), reviewedAnswers);
    }
}
