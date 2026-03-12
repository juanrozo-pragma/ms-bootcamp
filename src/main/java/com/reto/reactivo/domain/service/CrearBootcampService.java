package com.reto.reactivo.domain.service;

import com.reto.reactivo.domain.exception.BootcampException;
import com.reto.reactivo.domain.model.Bootcamp;
import com.reto.reactivo.domain.model.CapacidadRef;
import com.reto.reactivo.domain.port.in.CrearBootcampUseCase;
import com.reto.reactivo.domain.port.out.BootcampPersistencePort;
import com.reto.reactivo.domain.port.out.CapacidadClientPort;
import com.reto.reactivo.domain.port.out.ReporteClientPort;
import com.reto.reactivo.infrastructure.dto.ReporteBootcampRequest;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.Set;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class CrearBootcampService implements CrearBootcampUseCase {

    private final BootcampPersistencePort bootcampRepository;
    private final CapacidadClientPort capacidadClient;
    private final ReporteClientPort reporteClient;

    @Override
    public Mono<Bootcamp> ejecutar(String nombre, String descripcion, LocalDate fechaLanzamiento,
                                   Integer duracion, Set<Long> capacidadIds) {
        if (capacidadIds == null || capacidadIds.isEmpty()) {
            return Mono.error(new BootcampException("Debe asociar al menos 1 capacidad"));
        }
        if (capacidadIds.size() > 4) {
            return Mono.error(new BootcampException("No se pueden asociar más de 4 capacidades"));
        }

        return capacidadClient.obtenerCapacidadesPorIds(capacidadIds)
                .collectList()
                .flatMap(capacidadesEncontradas -> {
                    if (capacidadesEncontradas.size() != capacidadIds.size()) {
                        return Mono.error(new BootcampException("Algunas capacidades enviadas no existen"));
                    }

                    Set<CapacidadRef> refs = capacidadesEncontradas.stream()
                            .map(c -> CapacidadRef.builder()
                                    .id(c.getId())
                                    .nombre(c.getNombre())
                                    .build())
                            .collect(Collectors.toSet());

                    Bootcamp nuevoBootcamp = Bootcamp.newBuilder()
                            .nombre(nombre)
                            .descripcion(descripcion)
                            .fechaLanzamiento(fechaLanzamiento)
                            .duracion(duracion)
                            .capacidades(refs)
                            .build();

                    return bootcampRepository.save(nuevoBootcamp);
                })
                .doOnNext(savedBootcamp -> {
                    // Llamada ASINCRÓNICA al ms-reporte para registrar el nuevo bootcamp creado
                    ReporteBootcampRequest reporteRequest = new ReporteBootcampRequest();
                    reporteRequest.setBootcampId(savedBootcamp.getId());
                    reporteRequest.setNombre(savedBootcamp.getNombre());
                    reporteRequest.setDescripcion(savedBootcamp.getDescripcion());
                    reporteRequest.setFechaLanzamiento(savedBootcamp.getFechaLanzamiento());
                    reporteRequest.setDuracion(savedBootcamp.getDuracion());
                    reporteRequest.setCantidadCapacidades(savedBootcamp.getCapacidades().size());
                    reporteRequest.setCantidadTecnologias(calcularTotalTecnologias(savedBootcamp.getCapacidades()));

                    reporteClient.registrarReporte(reporteRequest)
                            .subscribe();
                });
    }

    private Integer calcularTotalTecnologias(Set<CapacidadRef> capacidades) {
        return capacidades.stream()
                .mapToInt(c -> c.getCantidadTecnologias() != null ? c.getCantidadTecnologias() : 0)
                .sum();
    }
}
