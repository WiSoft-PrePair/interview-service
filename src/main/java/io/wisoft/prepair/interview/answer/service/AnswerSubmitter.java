package io.wisoft.prepair.interview.answer.service;

import io.wisoft.prepair.interview.answer.dto.response.AnswerDetail;
import io.wisoft.prepair.interview.answer.entity.Answer;
import io.wisoft.prepair.interview.answer.entity.Feedback;
import io.wisoft.prepair.interview.external.openai.client.OpenAiFeedbackClient;
import io.wisoft.prepair.interview.question.entity.Question;
import io.wisoft.prepair.interview.question.service.QuestionReader;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class AnswerSubmitter {

    private final OpenAiFeedbackClient feedbackClient;
    private final QuestionReader questionReader;
    private final AnswerWriter answerWriter;

    public AnswerDetail submit(UUID questionId, UUID memberId, String answer) {
        // 01. 질문 조회 | 본인 질문만
        Question question = questionReader.getQuestion(questionId, memberId);

        // 02. 피드백 생성 | 질문과 답변으로 LLM 호출
        Feedback feedback = feedbackClient.generate(
                question.getQuestionTag(),
                question.getQuestion(),
                answer
        );

        // 03. 저장 | 질문을 답변 완료로 바꾸고 답변 저장
        Answer result = answerWriter.save(question, answer, feedback);

        return AnswerDetail.from(result);
    }
}
