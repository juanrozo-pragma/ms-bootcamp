package com.reto.reactivo.domain.port.in;

import com.reto.reactivo.domain.model.Bootcamp;
import reactor.core.publisher.Mono;

public interface ObtenerBootcampUseCase {
    Mono<Bootcamp> porId(Long id);
}
