package io.wisoft.prepair.interview.video.entity;

import java.util.List;

public record VideoHabit(
        String label,
        List<Integer> times
) {
}
