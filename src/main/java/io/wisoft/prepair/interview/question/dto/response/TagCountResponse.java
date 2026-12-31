package io.wisoft.prepair.interview.question.dto.response;

import io.wisoft.prepair.interview.question.dto.TagCount;
import io.wisoft.prepair.interview.question.entity.enums.QuestionTag;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public record TagCountResponse(
        long total,
        Map<QuestionTag, Long> counts
) {
    public static TagCountResponse of(long total, Map<QuestionTag, Long> counts) {
        return new TagCountResponse(total, counts);
    }

    public static TagCountResponse from(List<TagCount> tagCounts) {
        Map<QuestionTag, Long> counts = new EnumMap<>(QuestionTag.class);

        for (QuestionTag tag : QuestionTag.values()) {
            counts.put(tag, 0L);
        }

        tagCounts.forEach(tagCount ->
                counts.put(tagCount.tag(), tagCount.count())
        );

        long total = tagCounts.stream()
                .mapToLong(TagCount::count)
                .sum();

        return TagCountResponse.of(total, counts);
    }
}
