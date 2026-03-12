package com.reto.reactivo.domain.service;

import com.reto.reactivo.domain.exception.BootcampException;
import com.reto.reactivo.domain.port.in.EliminarBootcampUseCase;
import com.reto.reactivo.domain.port.out.BootcampPersistencePort;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class EliminarBootcampService implements EliminarBootcampUseCase {

    private final BootcampPersistencePort repository;

    @Override
    public Mono<Void> ejecutar(Long id) {
        return repository.existsById(id)
                .flatMap(exists -> {
                    if (!exists) {
                        return Mono.error(new BootcampException("Bootcamp con ID " + id + " no encontrado"));
                    }
                    return repository.deleteById(id);
                });
    }
}
