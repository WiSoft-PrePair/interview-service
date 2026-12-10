package io.wisoft.prepair.interview.external.gemini.support;

import io.wisoft.prepair.interview.external.gemini.dto.GeneratedVideoFeedback;
import io.wisoft.prepair.interview.external.gemini.dto.Habit;
import io.wisoft.prepair.interview.video.entity.VideoFeedback;
import io.wisoft.prepair.interview.video.entity.VideoHabit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Slf4j
@Component
public class VideoFeedbackConverter {

    public VideoFeedback convert(GeneratedVideoFeedback feedback) {
        return new VideoFeedback(
                feedback.transcript().strip(),
                feedback.improvedAnswer() == null ? null : feedback.improvedAnswer().strip(),
                feedback.gaze(),
                cleanHabits(feedback.habits())
        );
    }

    private List<VideoHabit> cleanHabits(List<Habit> habits) {
        List<VideoHabit> result = new ArrayList<>();

        if (habits == null) {
            return result;
        }

        for (Habit habit : habits) {
            // 01. 검증 | 빈 단어나 시점은 건너뜀
            if (habit == null
                    || !StringUtils.hasText(habit.label())
                    || habit.times() == null
                    || habit.times().isEmpty()
            ) {
                log.warn("Gemini 말버릇 제외: reason=잘못된 값, habit={}", habit);
                continue;
            }

            // 02. 정리 | 시점은 null을 빼고 시간순으로
            List<Integer> times = habit.times().stream()
                    .filter(Objects::nonNull)
                    .sorted()
                    .toList();

            result.add(new VideoHabit(habit.label().strip(), times));
        }
        return result;
    }
}
