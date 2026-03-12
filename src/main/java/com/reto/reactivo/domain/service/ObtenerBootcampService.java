package com.reto.reactivo.domain.service;

import com.reto.reactivo.domain.exception.BootcampException;
import com.reto.reactivo.domain.model.Bootcamp;
import com.reto.reactivo.domain.port.in.ObtenerBootcampUseCase;
import com.reto.reactivo.domain.port.out.BootcampPersistencePort;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class ObtenerBootcampService implements ObtenerBootcampUseCase {

    private final BootcampPersistencePort repository;

    @Override
    public Mono<Bootcamp> porId(Long id) {
        return repository.findById(id)
                .switchIfEmpty(Mono.error(
                        new BootcampException("Bootcamp no encontrado con ID: " + id)));
    }
}
