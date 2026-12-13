package com.sandeeprsuthar.studentapi.dto;

import org.springframework.data.domain.Page;

import java.util.List;

/**
 * A small, stable JSON shape for paged results (instead of serialising Spring's Page object).
 * Author: sandeeprsuthar
 */
public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages, boolean last) {

    public static <T> PageResponse<T> of(Page<T> p) {
        return new PageResponse<>(p.getContent(), p.getNumber(), p.getSize(), p.getTotalElements(), p.getTotalPages(), p.isLast());
    }
}
