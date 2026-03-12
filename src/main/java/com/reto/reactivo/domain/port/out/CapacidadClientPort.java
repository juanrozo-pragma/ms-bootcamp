package com.reto.reactivo.domain.port.out;

import com.reto.reactivo.domain.model.CapacidadRef;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Set;

public interface CapacidadClientPort {
    Flux<CapacidadRef> obtenerCapacidadesPorIds(Set<Long> ids);

    Mono<CapacidadRef> obtenerCapacidadPorId(Long id);
}
