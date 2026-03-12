package com.reto.reactivo.domain.service;

import com.reto.reactivo.domain.model.Bootcamp;
import com.reto.reactivo.domain.model.CapacidadRef;
import com.reto.reactivo.domain.port.out.BootcampPersistencePort;
import com.reto.reactivo.infrastructure.dto.PagedBootcampResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ListarBootcampsServiceTest {
    private BootcampPersistencePort repository;
    private ListarBootcampsService service;

    @BeforeEach
    void setUp() {
        repository = mock(BootcampPersistencePort.class);
        service = new ListarBootcampsService(repository);
    }

    @Test
    void listarBootcamps_retornaPaginadoCorrecto() {
        var cap1 = CapacidadRef.builder().id(1L).nombre("Java").build();
        var cap2 = CapacidadRef.builder().id(2L).nombre("Spring").build();
        var bootcamp1 = Bootcamp.newBuilder()
                .id(1L)
                .nombre("Bootcamp 1")
                .descripcion("Desc 1")
                .fechaLanzamiento(LocalDate.of(2024, 1, 1))
                .duracion(10)
                .capacidades(Set.of(cap1))
                .build();
        var bootcamp2 = Bootcamp.newBuilder()
                .id(2L)
                .nombre("Bootcamp 2")
                .descripcion("Desc 2")
                .fechaLanzamiento(LocalDate.of(2024, 2, 1))
                .duracion(20)
                .capacidades(Set.of(cap2))
                .build();
        when(repository.findAll(0, 2, "nombre", "ASC")).thenReturn(Flux.just(bootcamp1, bootcamp2));
        when(repository.countTotal()).thenReturn(Mono.just(2L));

        PagedBootcampResponse response = service.ejecutar(0, 2, "nombre", "asc").block();
        assertNotNull(response);
        assertEquals(2, response.getContent().size());
        assertEquals(0, response.getPage());
        assertEquals(2, response.getSize());
        assertEquals(2L, response.getTotalElements());
        assertEquals(1, response.getTotalPages());
        assertEquals("Bootcamp 1", response.getContent().get(0).getNombre());
        assertEquals("Bootcamp 2", response.getContent().get(1).getNombre());
    }
}