package com.reto.reactivo.infrastructure.adapter.out.client;

import com.reto.reactivo.domain.port.out.ReporteClientPort;
import com.reto.reactivo.infrastructure.dto.ReporteBootcampRequest;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class ReporteWebClientAdapter implements ReporteClientPort {

    private static final Logger log = LoggerFactory.getLogger(ReporteWebClientAdapter.class);

    private final WebClient reporteWebClient;  // bean que crearemos

    @Override
    public Mono<Void> registrarReporte(ReporteBootcampRequest request) {
        return reporteWebClient.post()
                .uri("/reportes")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(Void.class)
                .doOnSuccess(v -> log.info("Reporte enviado exitosamente para bootcamp {}", request.getBootcampId()))
                .onErrorResume(e -> {
                    log.error("Error enviando reporte a ms-reporte para bootcamp {}: {}",
                            request.getBootcampId(), e.getMessage());
                    return Mono.empty();  // no falla el flujo principal
                });
    }
}
