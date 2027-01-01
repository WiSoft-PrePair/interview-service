package io.wisoft.prepair.interview.common.support;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.Locale;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class KeywordNormalizer {

    // 검색어 정리 | 소문자·공백 제거로 쿼리 비교 방식과 맞추고, LIKE 특수문자(\ % _)는 글자 그대로 찾게 이스케이프
    public static String normalize(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return null;
        }

        return keyword.toLowerCase(Locale.ROOT)
                .replaceAll("\\s+", "")
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }
}
