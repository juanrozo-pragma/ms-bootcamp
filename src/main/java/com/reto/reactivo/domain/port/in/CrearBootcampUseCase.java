package com.reto.reactivo.domain.port.in;

import com.reto.reactivo.domain.model.Bootcamp;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.Set;

public interface CrearBootcampUseCase {
    Mono<Bootcamp> ejecutar(String nombre, String descripcion, LocalDate fechaLanzamiento, Integer duracion,
                            Set<Long> capacidadIds);
}
