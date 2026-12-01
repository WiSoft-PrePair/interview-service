package io.wisoft.prepair.interview.external.openai.client;

import io.wisoft.prepair.interview.answer.entity.Feedback;
import io.wisoft.prepair.interview.answer.entity.Highlight;
import io.wisoft.prepair.interview.common.exception.BusinessException;
import io.wisoft.prepair.interview.common.exception.ErrorCode;
import io.wisoft.prepair.interview.external.openai.dto.GeneratedFeedback;
import io.wisoft.prepair.interview.external.openai.dto.Comment;
import io.wisoft.prepair.interview.external.openai.prompt.FeedbackPrompt;
import io.wisoft.prepair.interview.external.openai.support.CallType;
import io.wisoft.prepair.interview.external.openai.support.OpenAiChat;
import io.wisoft.prepair.interview.question.entity.enums.QuestionTag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class OpenAiFeedbackClient {

    private final OpenAiChat openAiChat;
    private final FeedbackPrompt feedbackPrompt;

    public Feedback generate(QuestionTag tag, String question, String answer) {
        // 01. LLM 호출 | 피드백과 형광펜 생성
        GeneratedFeedback feedback = openAiChat.call(
                CallType.FEEDBACK,
                feedbackPrompt.system(),
                feedbackPrompt.user(tag, question, answer),
                new ParameterizedTypeReference<>() {
                });

        // 02. 검증 | summary·guide가 없으면 실패
        validate(feedback);

        // 03. 형광펜 변환 | 잘못된 값이거나 답변에서 못 찾으면 버림
        return new Feedback(
                feedback.summary().strip(),
                toHighlights(answer, feedback.comments()),
                feedback.guide().strip(),
                toFollowUps(feedback.followUps())
        );
    }

    private void validate(GeneratedFeedback feedback) {
        boolean invalid = !StringUtils.hasText(feedback.summary())
                || !StringUtils.hasText(feedback.guide());

        if (invalid) {
            log.warn("OpenAI 피드백 응답 검증 실패: {}", feedback);
            throw new BusinessException(ErrorCode.OPENAI_INVALID_RESPONSE);
        }
    }

    // 꼬리 질문 정리 | 없으면 빈 목록, 빈 줄은 뺀다
    private List<String> toFollowUps(List<String> followUps) {
        if (followUps == null) {
            return List.of();
        }

        return followUps.stream()
                .filter(StringUtils::hasText)
                .map(String::strip)
                .toList();
    }

    // 형광펜 목록 변환 | 잘못된 값이거나 답변에서 못 찾으면 버리고, 나머지만 순서대로 담는다
    private List<Highlight> toHighlights(String answer, List<Comment> comments) {
        List<Highlight> result = new ArrayList<>();

        if (comments == null) {
            return result;
        }

        for (Comment comment : comments) {
            // 01. 잘못된 값 | 구절이나 평가가 비었으면 버림
            if (comment == null
                    || !StringUtils.hasText(comment.phrase())
                    || !StringUtils.hasText(comment.content())
            ) {
                log.warn("OpenAI 형광펜 제외: reason=잘못된 값, comment={}", comment);
                continue;
            }

            // 02. 위치 | 답변에 정확히 한 번 나오면 그 부분만, 못 찾거나 두 번 이상 나오면 버림
            int start = answer.indexOf(comment.phrase());
            int end = start + comment.phrase().length();

            if (start < 0 || answer.indexOf(comment.phrase(), start + 1) >= 0) {
                log.warn("OpenAI 형광펜 제외: reason=위치 없음, comment={}", comment);
                continue;
            }

            result.add(new Highlight(start, end, comment.content().strip()));
        }

        return result;
    }
}
