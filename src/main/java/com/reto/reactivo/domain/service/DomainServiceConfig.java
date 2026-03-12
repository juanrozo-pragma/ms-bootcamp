package com.reto.reactivo.domain.service;

import com.reto.reactivo.domain.port.in.CrearBootcampUseCase;
import com.reto.reactivo.domain.port.in.EliminarBootcampUseCase;
import com.reto.reactivo.domain.port.in.ListarBootcampsUseCase;
import com.reto.reactivo.domain.port.in.ObtenerBootcampUseCase;
import com.reto.reactivo.domain.port.out.BootcampPersistencePort;
import com.reto.reactivo.domain.port.out.CapacidadClientPort;
import com.reto.reactivo.domain.port.out.ReporteClientPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DomainServiceConfig {
    @Bean
    public CrearBootcampUseCase crearBootcampUseCase(BootcampPersistencePort bootcampRepository,
                                                     CapacidadClientPort capacidadClient,
                                                     ReporteClientPort reporteClient) {
        return new CrearBootcampService(bootcampRepository, capacidadClient, reporteClient);
    }

    @Bean
    public EliminarBootcampUseCase eliminarBootcampUseCase(BootcampPersistencePort bootcampRepository) {
        return new EliminarBootcampService(bootcampRepository);
    }

    @Bean
    public ListarBootcampsUseCase listarBootcampsUseCase(BootcampPersistencePort bootcampRepository) {
        return new ListarBootcampsService(bootcampRepository);
    }

    @Bean
    public ObtenerBootcampUseCase obtenerBootcampUseCase(BootcampPersistencePort bootcampRepository) {
        return new ObtenerBootcampService(bootcampRepository);
    }

}
