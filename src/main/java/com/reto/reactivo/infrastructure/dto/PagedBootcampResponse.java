package com.reto.reactivo.infrastructure.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class PagedBootcampResponse {
    private List<BootcampResponse> content;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;
}
