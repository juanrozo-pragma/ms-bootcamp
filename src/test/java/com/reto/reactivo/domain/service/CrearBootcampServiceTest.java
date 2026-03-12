package com.reto.reactivo.domain.service;

import com.reto.reactivo.domain.exception.BootcampException;
import com.reto.reactivo.domain.model.Bootcamp;
import com.reto.reactivo.domain.model.CapacidadRef;
import com.reto.reactivo.domain.port.out.BootcampPersistencePort;
import com.reto.reactivo.domain.port.out.CapacidadClientPort;
import com.reto.reactivo.domain.port.out.ReporteClientPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CrearBootcampServiceTest {
    private BootcampPersistencePort bootcampRepository;
    private CapacidadClientPort capacidadClient;
    private ReporteClientPort reporteClient;
    private CrearBootcampService service;

    @BeforeEach
    void setUp() {
        bootcampRepository = mock(BootcampPersistencePort.class);
        capacidadClient = mock(CapacidadClientPort.class);
        reporteClient = mock(ReporteClientPort.class);
        service = new CrearBootcampService(bootcampRepository, capacidadClient, reporteClient);
    }

    @Test
    void crearBootcamp_exitoso() {
        Set<Long> capacidadIds = Set.of(1L, 2L);
        var cap1 = CapacidadRef.builder().id(1L).nombre("Java").build();
        var cap2 = CapacidadRef.builder().id(2L).nombre("Spring").build();
        when(capacidadClient.obtenerCapacidadesPorIds(capacidadIds)).thenReturn(Flux.just(cap1, cap2));
        Bootcamp bootcamp = Bootcamp.newBuilder()
                .nombre("Bootcamp Java")
                .descripcion("Desc")
                .fechaLanzamiento(LocalDate.now())
                .duracion(10)
                .capacidades(Set.of(cap1, cap2))
                .build();
        when(bootcampRepository.save(any())).thenReturn(Mono.just(bootcamp));
        when(reporteClient.registrarReporte(any())).thenReturn(Mono.empty());

        var result = service.ejecutar("Bootcamp Java", "Desc", LocalDate.now(), 10, capacidadIds).block();
        assertNotNull(result);
        assertEquals("Bootcamp Java", result.getNombre());
        assertEquals(2, result.getCapacidades().size());
    }

    @Test
    void crearBootcamp_sinCapacidades_lanzaExcepcion() {
        var ex = assertThrows(BootcampException.class, () ->
                service.ejecutar("Bootcamp Java", "Desc", LocalDate.now(), 10, Set.of()).block()
        );
        assertTrue(ex.getMessage().contains("al menos 1 capacidad"));
    }

    @Test
    void crearBootcamp_masDeCuatroCapacidades_lanzaExcepcion() {
        Set<Long> ids = Set.of(1L,2L,3L,4L,5L);
        var ex = assertThrows(BootcampException.class, () ->
                service.ejecutar("Bootcamp Java", "Desc", LocalDate.now(), 10, ids).block()
        );
        assertTrue(ex.getMessage().contains("más de 4 capacidades"));
    }

    @Test
    void crearBootcamp_capacidadNoExiste_lanzaExcepcion() {
        Set<Long> ids = Set.of(1L,2L);
        var cap1 = CapacidadRef.builder().id(1L).nombre("Java").build();
        when(capacidadClient.obtenerCapacidadesPorIds(ids)).thenReturn(Flux.just(cap1));
        var ex = assertThrows(BootcampException.class, () ->
                service.ejecutar("Bootcamp Java", "Desc", LocalDate.now(), 10, ids).block()
        );
        assertTrue(ex.getMessage().contains("no existen"));
    }
}