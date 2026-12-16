package io.wisoft.prepair.interview.video.service;

import io.wisoft.prepair.interview.common.response.CursorResponse;
import io.wisoft.prepair.interview.video.dto.request.VideoCursorRequest;
import io.wisoft.prepair.interview.video.dto.response.VideoSessionPreview;
import io.wisoft.prepair.interview.video.service.progress.VideoAssigner;
import io.wisoft.prepair.interview.video.dto.response.VideoReportResponse.ReviewedQuestion;
import io.wisoft.prepair.interview.video.dto.response.VideoQuotaResponse;
import io.wisoft.prepair.interview.video.dto.response.VideoReportResponse;
import io.wisoft.prepair.interview.video.entity.VideoAnswer;
import io.wisoft.prepair.interview.video.entity.VideoQuestion;
import io.wisoft.prepair.interview.video.entity.VideoSession;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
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

    public VideoQuotaResponse getQuota(UUID memberId) {
        int used = videoReader.countSessionsByDate(memberId, LocalDate.now());
        return VideoQuotaResponse.of(used, VideoAssigner.DAILY_LIMIT, VideoAssigner.DAILY_LIMIT - used);
    }

    public CursorResponse<VideoSessionPreview> getSessions(UUID memberId, VideoCursorRequest request) {
        // 01. 세션 조회 | 내 화상 면접을 최근 순으로, 세트 번호가 있으면 그 세트만
        Slice<VideoSession> sessions = videoReader.getSessions(
                memberId,
                request.setNo(),
                request.cursor(),
                PageRequest.of(0, request.size())
        );

        // 02. 첫 질문 조회 | 목록에 보여 줄 세트별 1번 질문 문장
        Map<Integer, String> firstQuestionBySet = videoReader.getFirstQuestions().stream()
                .collect(Collectors.toMap(VideoQuestion::getSetNo, VideoQuestion::getQuestion));

        // 03. 응답 조립 | 세션마다 세트의 첫 질문을 붙이고, 다음 페이지 커서는 마지막 세션의 생성 시각
        List<VideoSessionPreview> contents = sessions.getContent().stream()
                .map(session -> VideoSessionPreview.of(session, firstQuestionBySet.get(session.getSetNo())))
                .toList();

        Instant nextCursor = sessions.hasNext()
                ? sessions.getContent().getLast().getCreatedAt()
                : null;

        return CursorResponse.of(contents, nextCursor, sessions.hasNext());
    }

    public VideoReportResponse getReport(UUID memberId, UUID sessionId) {
        // 01. 세션 검증 | 회원의 세션 소유권과 리포트 생성 완료 여부 확인
        VideoSession session = videoReader.getReportReadySession(memberId, sessionId);

        // 02. 답변·질문 조회 | 세트 질문과 리뷰가 끝난(DONE) 답변
        List<VideoQuestion> questions = videoReader.getQuestions(session.getSetNo());
        List<VideoAnswer> answers = videoReader.getReviewedAnswers(sessionId);

        // 03. 질문별 조립 | 세트 질문마다 같은 번호의 답변을 붙이고, 답하지 않은 질문은 질문만 담음
        Map<Integer, VideoAnswer> answerBySeq = answers.stream()
                .collect(Collectors.toMap(VideoAnswer::getSeq, answer -> answer));

        List<ReviewedQuestion> reviewedQuestions = questions.stream()
                .map(question -> ReviewedQuestion.of(question, answerBySeq.get(question.getSeq())))
                .toList();

        return VideoReportResponse.of(session.getReport(), reviewedQuestions);
    }
}
