package com.englishlearner.common.dto;

import java.util.List;

public record PageResponse<T>(long total, int page, int size, List<T> items) {
    public static <T> PageResponse<T> of(long total, int page, int size, List<T> items) {
        return new PageResponse<>(total, page, size, items);
    }
}
