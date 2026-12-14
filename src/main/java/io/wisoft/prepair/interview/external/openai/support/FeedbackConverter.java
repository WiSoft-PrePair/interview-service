package io.wisoft.prepair.interview.external.openai.support;

import io.wisoft.prepair.interview.answer.entity.Feedback;
import io.wisoft.prepair.interview.answer.entity.Highlight;
import io.wisoft.prepair.interview.external.openai.dto.Comment;
import io.wisoft.prepair.interview.external.openai.dto.GeneratedFeedback;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class FeedbackConverter {

    private final FeedbackParser feedbackParser;

    public Feedback convert(String answer, String json) {
        // 01. 읽기 | JSON을 검증된 객체로
        GeneratedFeedback feedback = feedbackParser.parse(json);

        // 02. 변환 | 형광펜 위치를 찾고 꼬리 질문을 정리
        return new Feedback(
                feedback.summary().strip(),
                findHighlights(answer, feedback.comments()),
                feedback.guide().strip(),
                cleanFollowUps(feedback.followUps()),
                feedback.score()
        );
    }

    private List<Highlight> findHighlights(String answer, List<Comment> comments) {
        List<Highlight> highlights = new ArrayList<>();

        if (comments == null) {
            return highlights;
        }

        for (Comment comment : comments) {
            // 01. 검증 | 빈 구절이나 평가는 건너뜀
            if (comment == null
                    || !StringUtils.hasText(comment.phrase())
                    || !StringUtils.hasText(comment.content())
            ) {
                log.warn("OpenAI 형광펜 제외: reason=잘못된 값, comment={}", comment);
                continue;
            }

            // 02. 위치 | 답변에 정확히 한 번 나오면 그 부분만, 못 찾거나 두 번 이상 나오면 버림
            int start = answer.indexOf(comment.phrase());

            if (start < 0 || answer.indexOf(comment.phrase(), start + 1) >= 0) {
                log.warn("OpenAI 형광펜 제외: reason=위치 없음, comment={}", comment);
                continue;
            }
            int end = start + comment.phrase().length();
            highlights.add(new Highlight(start, end, comment.content().strip()));
        }
        return highlights;
    }

    private List<String> cleanFollowUps(List<String> followUps) {
        if (followUps == null) {
            return List.of();
        }

        return followUps.stream()
                .filter(StringUtils::hasText)
                .map(String::strip)
                .toList();
    }
}
