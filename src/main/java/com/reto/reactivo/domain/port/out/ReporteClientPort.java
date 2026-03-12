package com.reto.reactivo.domain.port.out;

import com.reto.reactivo.infrastructure.dto.ReporteBootcampRequest;
import reactor.core.publisher.Mono;

public interface ReporteClientPort {
    Mono<Void> registrarReporte(ReporteBootcampRequest request);
}
