package com.reto.reactivo.infrastructure.adapter.in.web;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.web.reactive.function.server.RequestPredicates.accept;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class BootcampRouter {

    @Bean
    public RouterFunction<ServerResponse> bootcampRoutes(BootcampHandler handler) {
        return route()
                .POST("/bootcamps", accept(APPLICATION_JSON), handler::crearBootcamp)
                .GET("/bootcamps", accept(APPLICATION_JSON), handler::listarBootcamps)
                .GET("/bootcamps/{id}", accept(APPLICATION_JSON), handler::obtenerBootcampPorId)
                .DELETE("/bootcamps/{id}", handler::eliminarBootcamp)
                .build();
    }
}
