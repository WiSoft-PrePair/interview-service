package io.wisoft.prepair.interview.eval;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.wisoft.prepair.interview.answer.entity.Feedback;
import io.wisoft.prepair.interview.external.openai.client.OpenAiTextFeedbackClient;
import io.wisoft.prepair.interview.external.openai.support.FeedbackConverter;
import io.wisoft.prepair.interview.external.openai.support.OpenAiChat;
import io.wisoft.prepair.interview.question.entity.enums.QuestionTag;
import io.wisoft.prepair.interview.support.TestcontainersConfiguration;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import tools.jackson.databind.json.JsonMapper;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 피드백 프롬프트 평가: 고정 답변 묶음(eval/feedback/answers.json)을 실제 피드백 생성 코드에 넣고 결과를 버전별 파일로 남긴다.
 * LLM을 실제로 부르므로 평소 테스트에서는 돌지 않고, eval.version 값을 줄 때만 돈다.
 */
@Tag("eval")
@EnabledIfSystemProperty(named = "eval.version", matches = ".+")
@SpringBootTest
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
class FeedbackEval {

    private static final Path ANSWERS = Path.of("eval/feedback/answers.json");
    private static final Path RESULTS = Path.of("eval/feedback/results");

    @Autowired
    private OpenAiTextFeedbackClient feedbackClient;

    @Autowired
    private FeedbackConverter feedbackConverter;

    @Autowired
    private JsonMapper jsonMapper;

    @Test
    void run() throws Exception {
        String version = System.getProperty("eval.version");
        EvalSet set = jsonMapper.readValue(ANSWERS.toFile(), EvalSet.class);

        // 01. 로그 수집 | 버려진 형광펜 수와 토큰은 로그에만 남아서 그대로 받아 센다
        ListAppender<ILoggingEvent> logs = listen(OpenAiTextFeedbackClient.class, FeedbackConverter.class, OpenAiChat.class);

        // 02. 실행 | 한 건씩 차례로 (로그를 건별로 나누려고), 실패해도 기록하고 다음 건으로
        List<Result> results = new ArrayList<>();
        String only = System.getProperty("eval.only", "");
        for (Item item : set.items()) {
            if (!only.isBlank() && !item.id().matches(only)) continue;
            logs.list.clear();
            long start = System.nanoTime();
            try {
                String json = feedbackClient.generate(QuestionTag.valueOf(item.tag()), item.question(), item.answer()).collect(Collectors.joining()).block();
                Feedback feedback = feedbackConverter.convert(item.answer(), json);
                results.add(Result.of(item, feedback, elapsed(start), logs.list, null));
            } catch (Exception e) {
                results.add(Result.of(item, null, elapsed(start), logs.list, e.getMessage()));
            }
        }

        // 03. 저장 | 전문은 json, 숫자 요약 + 사람 평가 빈칸은 csv
        Files.createDirectories(RESULTS);
        jsonMapper.writerWithDefaultPrettyPrinter().writeValue(RESULTS.resolve(version + ".json").toFile(), results);
        Files.writeString(RESULTS.resolve(version + ".csv"), Result.csv(results));
    }

    // 로그 받아 적기 | 주어진 클래스들의 로그를 한 통에 모은다
    private ListAppender<ILoggingEvent> listen(Class<?>... sources) {
        ListAppender<ILoggingEvent> appender = new ListAppender<>();
        appender.start();
        for (Class<?> source : sources) {
            ((Logger) LoggerFactory.getLogger(source)).addAppender(appender);
        }
        return appender;
    }

    private long elapsed(long start) {
        return TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record EvalSet(List<Item> items) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Item(String id, String tag, String type, String question, String answer) {
    }

    record Result(
            String id,
            String tag,
            String type,
            String answer,
            Feedback feedback,
            int highlights,
            int dropped,
            int summaryLength,
            int guideLength,
            long durationMs,
            Object inputTokens,
            Object outputTokens,
            String error
    ) {
        private static final String HEADER = "id,tag,type,highlights,dropped,summary_len,guide_len,duration_ms,input_tokens,output_tokens,error,사소한지적_없음,방향_적절,말투,틀린곳_짚음,메모";

        // 결과 한 줄 | 버린 형광펜은 '형광펜 제외' 로그 수, 토큰은 'OpenAI 호출 완료' 로그의 필드에서
        static Result of(Item item, Feedback feedback, long durationMs, List<ILoggingEvent> logs, String error) {
            int dropped = (int) logs.stream().filter(e -> e.getFormattedMessage().startsWith("[OpenAI] 형광펜 제외")).count();
            Map<String, Object> usage = new HashMap<>();
            logs.stream()
                    .filter(e -> e.getMessage().equals("[OpenAI] 호출 완료"))
                    .findFirst()
                    .ifPresent(e -> e.getKeyValuePairs().forEach(pair -> usage.put(pair.key, pair.value)));

            return new Result(
                    item.id(), item.tag(), item.type(), item.answer(), feedback,
                    feedback == null ? 0 : feedback.highlights().size(),
                    dropped,
                    feedback == null ? 0 : feedback.summary().length(),
                    feedback == null ? 0 : feedback.guide().length(),
                    durationMs, usage.get("inputTokens"), usage.get("outputTokens"), error
            );
        }

        static String csv(List<Result> results) {
            return HEADER + "\n" + results.stream()
                    .map(r -> String.join(",",
                            r.id(), r.tag(), r.type(),
                            String.valueOf(r.highlights()), String.valueOf(r.dropped()),
                            String.valueOf(r.summaryLength()), String.valueOf(r.guideLength()),
                            String.valueOf(r.durationMs()), String.valueOf(r.inputTokens()), String.valueOf(r.outputTokens()),
                            r.error() == null ? "" : "\"" + r.error().replace("\"", "'") + "\"",
                            "", "", "", "", ""))
                    .collect(Collectors.joining("\n")) + "\n";
        }
    }
}
