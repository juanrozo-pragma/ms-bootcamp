package com.reto.reactivo.domain.port.out;

import com.reto.reactivo.domain.model.Bootcamp;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface BootcampPersistencePort {
    Mono<Bootcamp> save(Bootcamp bootcamp);

    Flux<Bootcamp> findAll(int page, int size, String orderBy, String direction);

    Mono<Long> countTotal();

    Mono<Void> deleteById(Long id);

    Mono<Boolean> existsById(Long id);

    Mono<Bootcamp> findById(Long id);
}
