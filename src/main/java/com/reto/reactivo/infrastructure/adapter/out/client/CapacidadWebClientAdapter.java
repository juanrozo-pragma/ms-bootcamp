package com.reto.reactivo.infrastructure.adapter.out.client;

import com.reto.reactivo.domain.model.CapacidadRef;
import com.reto.reactivo.domain.port.out.CapacidadClientPort;
import com.reto.reactivo.infrastructure.dto.PagedCapacidadResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class CapacidadWebClientAdapter implements CapacidadClientPort {

    private final WebClient webClient;

    private static final String CAPACIDADES_URL = "/capacidades";
    private static final Logger log = LoggerFactory.getLogger(CapacidadWebClientAdapter.class);

    @Autowired
    public CapacidadWebClientAdapter(@Qualifier("capacidadWebClient") WebClient webClient) {
        this.webClient = webClient;
    }

    @Override
    public Flux<CapacidadRef> obtenerCapacidadesPorIds(Set<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Flux.empty();
        }

        String idsParam = ids.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","));

        log.info("Consultando capacidades con ids: {}", idsParam);

        return webClient.get()
                .uri(CAPACIDADES_URL + "/by-ids?ids=" + idsParam)
                .retrieve()
                .bodyToFlux(com.reto.reactivo.infrastructure.dto.CapacidadDetalleDto.class)
                .map(cap -> CapacidadRef.builder()
                        .id(cap.getId())
                        .nombre(cap.getNombre())
                        .cantidadTecnologias(cap.getTecnologias() != null ? cap.getTecnologias().size() : 0)
                        .build())
                .doOnNext(cap -> log.info("Recibida capacidad: {}", cap))
                .doOnComplete(() -> log.info("Consulta de capacidades completada"))
                .onErrorMap(e -> new RuntimeException("Error al consultar capacidades: " + e.getMessage()));
    }

    @Override
    public Mono<CapacidadRef> obtenerCapacidadPorId(Long id) {
        return webClient.get()
                .uri(CAPACIDADES_URL + "/{id}", id)
                .retrieve()
                .bodyToMono(CapacidadRef.class)
                .onErrorMap(e -> new RuntimeException("Capacidad no encontrada o error: " + e.getMessage()));
    }
}
