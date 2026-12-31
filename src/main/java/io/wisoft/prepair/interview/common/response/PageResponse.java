package io.wisoft.prepair.interview.common.response;

import java.util.List;

public record PageResponse<T>(
        List<T> contents,
        long total
) {
    public static <T> PageResponse<T> of(List<T> contents, long total) {
        return new PageResponse<>(contents, total);
    }
}
