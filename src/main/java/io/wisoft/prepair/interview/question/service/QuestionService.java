package io.wisoft.prepair.interview.question.service;

import io.wisoft.prepair.interview.common.response.CursorResponse;
import io.wisoft.prepair.interview.question.dto.TagCount;
import io.wisoft.prepair.interview.question.dto.request.QuestionCursorRequest;
import io.wisoft.prepair.interview.question.dto.response.QuestionDetail;
import io.wisoft.prepair.interview.question.dto.response.QuestionPreview;
import io.wisoft.prepair.interview.question.dto.response.QuestionQuota;
import io.wisoft.prepair.interview.question.dto.response.TagCountResponse;
import io.wisoft.prepair.interview.question.entity.Question;
import io.wisoft.prepair.interview.question.entity.enums.QuestionTag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class QuestionService {

    private final QuestionReader questionReader;

    public CursorResponse<QuestionPreview> getQuestions(UUID memberId, QuestionCursorRequest request) {
        Slice<Question> questions = questionReader.getQuestions(
                memberId,
                request.tag(),
                normalize(request.keyword()),
                request.cursor(),
                PageRequest.of(0, request.size())
        );

        List<QuestionPreview> contents = questions.getContent().stream()
                .map(QuestionPreview::from)
                .toList();

        Instant nextCursor = questions.hasNext()
                ? questions.getContent().getLast().getCreatedAt()
                : null;

        return CursorResponse.of(contents, nextCursor, questions.hasNext());
    }

    public QuestionDetail getQuestion(UUID questionId, UUID memberId) {
        Question question = questionReader.getQuestion(questionId, memberId);
        return QuestionDetail.from(question);
    }

    // 검색어 정리 | 소문자·공백 제거로 쿼리 비교 방식과 맞추고, LIKE 특수문자(\ % _)는 글자 그대로 찾게 이스케이프
    private String normalize(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return null;
        }

        return keyword.toLowerCase(Locale.ROOT)
                .replaceAll("\\s+", "")
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }

    public TagCountResponse getTagCounts(UUID memberId) {
        List<TagCount> tagCounts = questionReader.countByTag(memberId);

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

    public QuestionQuota getQuota(UUID memberId) {
        int used = questionReader.countToday(
                memberId,
                LocalDate.now(ZoneId.of("Asia/Seoul"))
        );

        return QuestionQuota.of(used, QuestionAssigner.DAILY_LIMIT, QuestionAssigner.DAILY_LIMIT - used);
    }
}
