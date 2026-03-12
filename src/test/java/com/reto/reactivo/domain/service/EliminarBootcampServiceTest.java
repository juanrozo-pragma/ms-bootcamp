package com.reto.reactivo.domain.service;

import com.reto.reactivo.domain.exception.BootcampException;
import com.reto.reactivo.domain.port.out.BootcampPersistencePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EliminarBootcampServiceTest {
    private BootcampPersistencePort repository;
    private EliminarBootcampService service;

    @BeforeEach
    void setUp() {
        repository = mock(BootcampPersistencePort.class);
        service = new EliminarBootcampService(repository);
    }

    @Test
    void eliminarBootcamp_exitoso() {
        Long id = 1L;
        when(repository.existsById(id)).thenReturn(Mono.just(true));
        when(repository.deleteById(id)).thenReturn(Mono.empty());

        assertDoesNotThrow(() -> service.ejecutar(id).block());
        verify(repository).deleteById(id);
    }

    @Test
    void eliminarBootcamp_noExiste_lanzaExcepcion() {
        Long id = 2L;
        when(repository.existsById(id)).thenReturn(Mono.just(false));

        BootcampException ex = assertThrows(BootcampException.class, () -> service.ejecutar(id).block());
        assertTrue(ex.getMessage().contains("no encontrado"));
        verify(repository, never()).deleteById(any());
    }
}