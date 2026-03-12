package com.reto.reactivo.infrastructure.adapter.in.web;

import com.reto.reactivo.domain.port.in.CrearBootcampUseCase;
import com.reto.reactivo.domain.port.in.EliminarBootcampUseCase;
import com.reto.reactivo.domain.port.in.ListarBootcampsUseCase;
import com.reto.reactivo.domain.port.in.ObtenerBootcampUseCase;
import com.reto.reactivo.infrastructure.dto.BootcampRequest;
import com.reto.reactivo.infrastructure.dto.BootcampResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.net.URI;

@Component
@RequiredArgsConstructor
public class BootcampHandler {

    private final CrearBootcampUseCase crearUseCase;
    private final ListarBootcampsUseCase listarUseCase;
    private final EliminarBootcampUseCase eliminarUseCase;
    private final ObtenerBootcampUseCase obtenerUseCase;

    public Mono<ServerResponse> crearBootcamp(ServerRequest request) {
        return request.bodyToMono(BootcampRequest.class)
                .flatMap(req -> crearUseCase.ejecutar(
                        req.getNombre(),
                        req.getDescripcion(),
                        req.getFechaLanzamiento(),
                        req.getDuracion(),
                        req.getCapacidadIds()
                ))
                .flatMap(bootcamp -> {
                    BootcampResponse response = new BootcampResponse();
                    response.setId(bootcamp.getId());
                    response.setNombre(bootcamp.getNombre());
                    response.setDescripcion(bootcamp.getDescripcion());
                    response.setFechaLanzamiento(bootcamp.getFechaLanzamiento());
                    response.setDuracion(bootcamp.getDuracion());
                    response.setCapacidades(bootcamp.getCapacidades());
                    return ServerResponse
                        .created(URI.create("/bootcamps/" + bootcamp.getId()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(response);
                })
                .onErrorResume(Exception.class, e ->
                        ServerResponse.badRequest().bodyValue(e.getMessage()));
    }

    public Mono<ServerResponse> listarBootcamps(ServerRequest request) {
        int page = Integer.parseInt(request.queryParam("page").orElse("0"));
        int size = Integer.parseInt(request.queryParam("size").orElse("10"));
        String orderBy = request.queryParam("orderBy").orElse("nombre");
        String direction = request.queryParam("direction").orElse("ASC");

        return listarUseCase.ejecutar(page, size, orderBy, direction)
                .flatMap(paged -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(paged));
    }

    public Mono<ServerResponse> eliminarBootcamp(ServerRequest request) {
        Long id = Long.valueOf(request.pathVariable("id"));
        return eliminarUseCase.ejecutar(id)
                .then(ServerResponse.noContent().build())
                .onErrorResume(Exception.class, e ->
                        ServerResponse.badRequest().bodyValue(e.getMessage()));
    }

    public Mono<ServerResponse> obtenerBootcampPorId(ServerRequest request) {
        Long id = Long.valueOf(request.pathVariable("id"));
        return obtenerUseCase.porId(id)
                .flatMap(bootcamp -> {
                    BootcampResponse response = new BootcampResponse();
                    response.setId(bootcamp.getId());
                    response.setNombre(bootcamp.getNombre());
                    response.setDescripcion(bootcamp.getDescripcion());
                    response.setFechaLanzamiento(bootcamp.getFechaLanzamiento());
                    response.setDuracion(bootcamp.getDuracion());
                    response.setCapacidades(bootcamp.getCapacidades());
                    return ServerResponse.ok()
                            .contentType(MediaType.APPLICATION_JSON)
                            .bodyValue(response);
                })
                .onErrorResume(Exception.class, e ->
                        ServerResponse.badRequest().bodyValue(e.getMessage()));
    }
}
