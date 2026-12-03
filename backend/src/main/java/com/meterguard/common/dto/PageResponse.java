package com.meterguard.common.dto;

import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Provides a consistent pagination contract across all
 * MeterGuard APIs without exposing Spring Data internals.
 */

public record PageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last
)
{
    public static <T> PageResponse<T> from(Page<T> result){
        return new PageResponse<>(
                result.getContent(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages(),
                result.isFirst(),
                result.isLast()
        );
    }
}
