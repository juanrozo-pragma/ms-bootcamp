package com.reto.reactivo.domain.service;

import com.reto.reactivo.domain.exception.BootcampException;
import com.reto.reactivo.domain.model.Bootcamp;
import com.reto.reactivo.domain.model.CapacidadRef;
import com.reto.reactivo.domain.port.out.BootcampPersistencePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ObtenerBootcampServiceTest {
    private BootcampPersistencePort repository;
    private ObtenerBootcampService service;

    @BeforeEach
    void setUp() {
        repository = mock(BootcampPersistencePort.class);
        service = new ObtenerBootcampService(repository);
    }

    @Test
    void porId_retornaBootcamp_siExiste() {
        var bootcamp = Bootcamp.newBuilder()
                .id(1L)
                .nombre("Bootcamp Test")
                .descripcion("Desc")
                .fechaLanzamiento(LocalDate.of(2025, 1, 1))
                .duracion(10)
                .capacidades(Set.of(CapacidadRef.builder().id(1L).nombre("Java").build()))
                .build();
        when(repository.findById(1L)).thenReturn(Mono.just(bootcamp));

        Bootcamp result = service.porId(1L).block();
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Bootcamp Test", result.getNombre());
    }

    @Test
    void porId_lanzaExcepcion_siNoExiste() {
        when(repository.findById(2L)).thenReturn(Mono.empty());
        BootcampException ex = assertThrows(BootcampException.class, () -> service.porId(2L).block());
        assertTrue(ex.getMessage().contains("no encontrado"));
    }
}