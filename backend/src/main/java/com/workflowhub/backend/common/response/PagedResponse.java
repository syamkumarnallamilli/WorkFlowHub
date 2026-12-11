package com.workflowhub.backend.common.response;

import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Stable pagination envelope for list endpoints.
 * page is zero-based; size is bounded by the endpoint.
 */
public record PagedResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {

    public static <T> PagedResponse<T> from(Page<T> page) {
        return new PagedResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }
}
