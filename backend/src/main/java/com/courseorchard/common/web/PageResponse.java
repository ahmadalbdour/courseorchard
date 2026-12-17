package com.courseorchard.common.web;

import java.util.List;

/** One page of a long list: the JSON shape { content, page, size, totalElements, totalPages }. */
public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages) {

    /** Cuts the page out of the whole list (pages count from 0). */
    public static <T> PageResponse<T> of(List<T> all, int page, int size) {
        int from = Math.min(page * size, all.size());
        int to = Math.min(from + size, all.size());
        int totalPages = (all.size() + size - 1) / size;
        return new PageResponse<>(all.subList(from, to), page, size, all.size(), totalPages);
    }
}
