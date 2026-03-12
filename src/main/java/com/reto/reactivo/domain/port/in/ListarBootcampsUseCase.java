package com.reto.reactivo.domain.port.in;

import com.reto.reactivo.infrastructure.dto.PagedBootcampResponse;
import reactor.core.publisher.Mono;

public interface ListarBootcampsUseCase {
    Mono<PagedBootcampResponse> ejecutar(int page, int size, String orderBy, String direction);
}
