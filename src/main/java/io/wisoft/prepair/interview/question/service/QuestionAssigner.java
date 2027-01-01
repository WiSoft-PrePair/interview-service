package io.wisoft.prepair.interview.question.service;

import io.wisoft.prepair.interview.common.exception.BusinessException;
import io.wisoft.prepair.interview.common.exception.ErrorCode;
import io.wisoft.prepair.interview.external.member.MemberServiceClient;
import io.wisoft.prepair.interview.external.member.dto.MemberProfile;
import io.wisoft.prepair.interview.question.dto.response.QuestionDetail;
import io.wisoft.prepair.interview.question.entity.Question;
import io.wisoft.prepair.interview.question.entity.PoolQuestion;
import io.wisoft.prepair.interview.question.entity.enums.Job;
import io.wisoft.prepair.interview.question.entity.enums.QuestionTag;
import io.wisoft.prepair.interview.question.service.pool.QuestionPoolReader;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class QuestionAssigner {

    // 하루 한도 | Question의 CHECK(daily_seq 1~3)와 같이 바꿀 것
    public static final int DAILY_LIMIT = 3;

    private final MemberServiceClient memberClient;
    private final QuestionReader questionReader;
    private final QuestionWriter questionWriter;
    private final QuestionPoolReader poolReader;

    public QuestionDetail assign(UUID memberId, QuestionTag tag) {
        LocalDate today = LocalDate.now();

        // 01. 한도 확인 | 오늘 받은 개수를 돌려줌
        int todayCount = checkLimit(memberId, today);

        // 02. 직무 조회 | member 서비스에서 회원 직무 코드
        Job job = getJob(memberId);

        // 03. 풀에서 고르기 | 직무·분류에서 아직 안 받은 질문 하나
        PoolQuestion poolQuestion = pick(job, tag, memberId);

        // 04. 저장 | 오늘 순번과 함께
        Question question = questionWriter.save(memberId, poolQuestion, today, todayCount + 1);

        return QuestionDetail.from(question);
    }

    private int checkLimit(UUID memberId, LocalDate today) {
        int todayCount = questionReader.countToday(memberId, today);

        if (todayCount >= DAILY_LIMIT) {
            throw new BusinessException(ErrorCode.DAILY_LIMIT_EXCEEDED);
        }

        return todayCount;
    }

    private Job getJob(UUID memberId) {
        MemberProfile member = memberClient.getMember(memberId);

        if (member.job() == null || member.job().isBlank()) {
            throw new BusinessException(ErrorCode.JOB_NOT_SET);
        }

        return Job.valueOf(member.job());
    }

    private PoolQuestion pick(Job job, QuestionTag tag, UUID memberId) {
        return poolReader.pickUnassigned(job, tag, memberId)
                .orElseThrow(() -> {
                    log.atWarn()
                            .addKeyValue("job", job)
                            .addKeyValue("tag", tag)
                            .log("[질문 풀] 질문 배정 실패 | 남은 질문 없음");
                    return new BusinessException(ErrorCode.QUESTION_POOL_EXHAUSTED);
                });
    }
}
