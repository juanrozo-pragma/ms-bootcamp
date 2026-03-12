package com.reto.reactivo.domain.service;

import com.reto.reactivo.domain.port.in.ListarBootcampsUseCase;
import com.reto.reactivo.domain.port.out.BootcampPersistencePort;
import com.reto.reactivo.infrastructure.dto.BootcampResponse;
import com.reto.reactivo.infrastructure.dto.PagedBootcampResponse;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class ListarBootcampsService implements ListarBootcampsUseCase {

    private final BootcampPersistencePort repository;

    @Override
    public Mono<PagedBootcampResponse> ejecutar(int page, int size, String orderBy, String direction) {
        return repository.findAll(page, size, orderBy, direction.toUpperCase())
                .collectList()
                .zipWith(repository.countTotal())
                .map(tuple -> {
                    var bootcamps = tuple.getT1();
                    long total = tuple.getT2();

                    var content = bootcamps.stream()
                            .map(b -> {
                                BootcampResponse response = new BootcampResponse();
                                response.setId(b.getId());
                                response.setNombre(b.getNombre());
                                response.setDescripcion(b.getDescripcion());
                                response.setFechaLanzamiento(b.getFechaLanzamiento());
                                response.setDuracion(b.getDuracion());
                                response.setCapacidades(b.getCapacidades());
                                return response;
                            })
                            .toList();

                    return PagedBootcampResponse.builder()
                            .content(content)
                            .page(page)
                            .size(size)
                            .totalElements(total)
                            .totalPages((int) Math.ceil((double) total / size))
                            .build();
                });
    }
}
