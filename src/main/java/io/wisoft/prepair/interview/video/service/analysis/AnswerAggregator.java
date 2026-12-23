package io.wisoft.prepair.interview.video.service.analysis;

import datadog.trace.api.Trace;
import io.wisoft.prepair.interview.video.dto.AggregatedAnswers;
import io.wisoft.prepair.interview.video.entity.VideoAnswer;
import io.wisoft.prepair.interview.video.entity.vo.AnswerReview;
import io.wisoft.prepair.interview.video.entity.vo.AnswerWord;
import io.wisoft.prepair.interview.video.entity.vo.Filler;
import io.wisoft.prepair.interview.video.entity.vo.Pace;
import io.wisoft.prepair.interview.video.entity.vo.Pace.AnswerStart;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

@Component
public class AnswerAggregator {

    private static final int WINDOW_SECONDS = 10;
    private static final int STEP_SECONDS = 5;
    private static final int FILLER_LIMIT = 4;

    private static final Pattern HANGUL = Pattern.compile("[가-힣]");
    private static final Pattern FOREIGN = Pattern.compile("[A-Za-z0-9]+");
    private static final String PUNCTUATION = "[^\\p{L}\\p{N}]";

    @Trace(
            operationName = "video.report",
            resourceName = "video.report.aggregate"
    )
    public AggregatedAnswers aggregate(List<VideoAnswer> answers) {
        // 01. 답변 정렬 | 그래프가 답변 순서대로 그려지도록 번호순 정렬
        List<VideoAnswer> sorted = answers.stream()
                .sorted(Comparator.comparingInt(VideoAnswer::getSeq))
                .toList();

        List<AnswerReview> reviews = sorted.stream()
                .map(VideoAnswer::getReview)
                .toList();

        // 02. 답변 시작 시각 | 앞 답변 길이를 누적해 면접 전체 기준 시작 시각 계산, 계산용이라 소수 유지
        List<Double> offsets = toOffsets(reviews);

        // 03. 시간축 잇기 | 답변마다 시작 시각만큼 단어 시각을 뒤로 미룸
        List<AnswerWord> words = toTimeline(reviews, offsets);

        // 04. 면접 시간 | 이어 붙인 시간축에서 마지막 단어가 끝난 시각
        double duration = words.isEmpty()
                ? 0
                : words.getLast().end();

        // 05. 말 속도 | 전체 평균과 5초마다 앞뒤 10초 창의 음절/분, 답변 경계는 저장용으로 초 단위 반올림
        Pace pace = new Pace(
                averagePace(words, duration),
                paceOverTime(words, duration),
                toAnswerStarts(sorted, offsets)
        );

        // 06. 군말 | 모든 답변의 군말을 부호 떼고 세어 많은 순 4개
        List<Filler> fillers = toFillers(reviews);

        return new AggregatedAnswers((int) Math.round(duration), pace, fillers);
    }

    private List<Double> toOffsets(List<AnswerReview> reviews) {
        List<Double> offsets = new ArrayList<>();
        double offset = 0;

        for (AnswerReview review : reviews) {
            offsets.add(offset);

            List<AnswerWord> words = review.words();
            offset += words.isEmpty()
                    ? 0
                    : words.getLast().end();
        }
        return offsets;
    }

    private List<AnswerStart> toAnswerStarts(List<VideoAnswer> answers, List<Double> offsets) {
        List<AnswerStart> starts = new ArrayList<>();

        for (int i = 0; i < answers.size(); i++) {
            starts.add(
                    new AnswerStart(answers.get(i).getSeq(), (int) Math.round(offsets.get(i)))
            );
        }
        return starts;
    }

    private List<AnswerWord> toTimeline(List<AnswerReview> reviews, List<Double> offsets) {
        List<AnswerWord> words = new ArrayList<>();

        for (int i = 0; i < reviews.size(); i++) {
            double offset = offsets.get(i);

            for (AnswerWord word : reviews.get(i).words()) {
                words.add(
                        new AnswerWord(word.word(), word.start() + offset, word.end() + offset)
                );
            }
        }
        return words;
    }

    private int averagePace(List<AnswerWord> words, double duration) {
        int syllables = words.stream()
                .mapToInt(word -> countSyllables(word.word()))
                .sum();

        return perMinute(syllables, duration);
    }

    private List<Integer> paceOverTime(List<AnswerWord> words, double duration) {
        if (duration == 0) {
            return List.of();
        }

        // 5초마다 점을 찍고, 점마다 앞뒤 5초(창 10초)에 말한 음절로 속도 계산. 양 끝 창은 길이를 유지한 채 면접 범위 안으로 밀어 넣음
        int pointCount = Math.max(2, (int) Math.round(duration / STEP_SECONDS) + 1);
        double step = duration / (pointCount - 1);
        double window = Math.min(WINDOW_SECONDS, duration);
        double half = window / 2;
        List<Integer> points = new ArrayList<>();

        for (int i = 0; i < pointCount; i++) {
            double from = Math.min(Math.max(0, i * step - half), duration - window);
            double to = from + window;
            int syllables = 0;

            for (AnswerWord word : words) {
                double middle = (word.start() + word.end()) / 2;

                if (middle >= from && middle < to) {
                    syllables += countSyllables(word.word());
                }
            }

            points.add(perMinute(syllables, to - from));
        }

        return points;
    }

    private List<Filler> toFillers(List<AnswerReview> reviews) {
        // 01. 분석 여부 확인 | 무음을 제외하고 말버릇 분석에 성공한 답변이 없으면 분석 불가 처리
        if (reviews.stream()
                .filter(review -> !review.words().isEmpty())
                .allMatch(review -> review.fillerIndexes() == null)) {
            return null;
        }

        Map<String, Integer> countByWord = new LinkedHashMap<>();

        for (AnswerReview review : reviews) {
            if (review.fillerIndexes() == null) {
                continue;
            }

            for (int index : review.fillerIndexes()) {
                String word = review.words()
                        .get(index)
                        .word()
                        .replaceAll(PUNCTUATION, "");

                countByWord.merge(word, 1, Integer::sum);
            }
        }

        return countByWord.entrySet().stream()
                .map(entry -> new Filler(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparingInt(Filler::count).reversed())
                .limit(FILLER_LIMIT)
                .toList();
    }

    private int perMinute(int syllables, double seconds) {
        return seconds == 0
                ? 0
                : (int) Math.round(syllables * 60 / seconds);
    }

    private int countSyllables(String word) {
        return (int) (HANGUL.matcher(word).results().count() + FOREIGN.matcher(word).results().count());
    }
}
