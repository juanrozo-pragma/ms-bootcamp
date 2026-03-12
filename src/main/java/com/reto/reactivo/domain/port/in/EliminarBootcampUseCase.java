package com.reto.reactivo.domain.port.in;

import reactor.core.publisher.Mono;

public interface EliminarBootcampUseCase {
    Mono<Void> ejecutar(Long id);
}
