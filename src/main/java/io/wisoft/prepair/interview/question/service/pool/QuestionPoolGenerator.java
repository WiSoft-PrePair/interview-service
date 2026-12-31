package io.wisoft.prepair.interview.question.service.pool;

import io.wisoft.prepair.interview.external.openai.client.OpenAiEmbeddingClient;
import io.wisoft.prepair.interview.external.openai.client.OpenAiQuestionClient;
import io.wisoft.prepair.interview.external.openai.dto.GeneratedQuestion;
import io.wisoft.prepair.interview.external.openai.dto.ComparisonQuestion;
import io.wisoft.prepair.interview.question.entity.enums.Job;
import io.wisoft.prepair.interview.question.entity.PoolQuestion;
import io.wisoft.prepair.interview.question.entity.enums.QuestionTag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class QuestionPoolGenerator {

    private static final double CANDIDATE_MIN_SIMILARITY = 0.4;
    private static final int CANDIDATE_LIMIT = 5;

    private final OpenAiQuestionClient questionClient;
    private final OpenAiEmbeddingClient embeddingClient;
    private final QuestionPoolReader poolReader;
    private final QuestionPoolWriter poolWriter;

    @Async("questionPoolExecutor")
    public void execute(Job job, int countPerTag) {
        long startedAt = System.nanoTime();

        // 직무 선택 | job이 없으면 전체 직무
        List<Job> jobs = job == null
                ? List.of(Job.values())
                : List.of(job);

        int succeeded = 0;
        int failed = 0;

        for (Job target : jobs) {
            for (QuestionTag tag : QuestionTag.values()) {
                try {
                    generate(target, tag, countPerTag);
                    succeeded++;
                } catch (Exception e) {
                    failed++;
                    log.atError()
                            .setCause(e)
                            .addKeyValue("job", target)
                            .addKeyValue("tag", tag)
                            .log("[질문 풀] 생성 실패 | 해당 항목 제외");
                }
            }
        }

        long durationMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startedAt);
        log.atInfo()
                .addKeyValue("jobs", jobs.size())
                .addKeyValue("countPerTag", countPerTag)
                .addKeyValue("succeeded", succeeded)
                .addKeyValue("failed", failed)
                .addKeyValue("durationMs", durationMs)
                .log("[질문 풀] 생성 완료");
    }

    private void generate(Job job, QuestionTag tag, int count) {
        // 01. 질문 생성 | 직무·분류에 맞는 새 질문 count개
        List<GeneratedQuestion> questions = questionClient.generate(job.getTitle(), tag, count);

        // 02. 임베딩 | 새 질문을 한 번에 벡터로
        List<float[]> embeddings = embedQuestions(questions);

        // 03. 비슷한 질문 조회 | 같은 직무·분류의 기존 질문과 비교할 후보
        List<ComparisonQuestion> comparisons = getComparisons(job, tag, questions, embeddings);

        // 04. 중복 판정 | LLM이 기존 질문과 겹치는 새 질문을 고름
        Set<Integer> duplicateIndexes = compareQuestions(comparisons);

        // 05. 저장 | 중복을 뺀 나머지만
        poolWriter.saveUnique(job, tag, questions, embeddings, duplicateIndexes);
    }

    private List<float[]> embedQuestions(List<GeneratedQuestion> questions) {
        List<String> texts = questions.stream()
                .map(GeneratedQuestion::question)
                .toList();

        return embeddingClient.embed(texts);
    }

    private List<ComparisonQuestion> getComparisons(Job job, QuestionTag tag, List<GeneratedQuestion> questions, List<float[]> embeddings) {
        List<ComparisonQuestion> comparisons = new ArrayList<>();

        for (int i = 0; i < questions.size(); i++) {
            List<PoolQuestion> similarQuestions = poolReader.findSimilar(
                    job,
                    tag,
                    embeddings.get(i),
                    CANDIDATE_MIN_SIMILARITY,
                    CANDIDATE_LIMIT
            );

            if (similarQuestions.isEmpty()) continue;

            List<String> similarTexts = similarQuestions.stream()
                    .map(PoolQuestion::getQuestion)
                    .toList();

            comparisons.add(new ComparisonQuestion(i, questions.get(i).question(), similarTexts));
        }
        return comparisons;
    }

    private Set<Integer> compareQuestions(List<ComparisonQuestion> comparisons) {
        if (comparisons.isEmpty()) {
            return Set.of();
        }

        return questionClient.compare(comparisons);
    }
}
