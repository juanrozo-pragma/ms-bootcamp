package com.reto.reactivo.infrastructure.adapter.out.r2dbc;

import com.reto.reactivo.domain.model.Bootcamp;
import com.reto.reactivo.domain.model.CapacidadRef;
import com.reto.reactivo.domain.port.out.BootcampPersistencePort;
import com.reto.reactivo.domain.port.out.CapacidadClientPort;
import io.r2dbc.spi.Row;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.Set;
import java.util.stream.Collectors;

@Repository
public class BootcampR2dbcRepository implements BootcampPersistencePort {

    private final DatabaseClient databaseClient;
    private final CapacidadClientPort capacidadClient;

    public BootcampR2dbcRepository(DatabaseClient databaseClient, CapacidadClientPort capacidadClient) {
        this.databaseClient = databaseClient;
        this.capacidadClient = capacidadClient;
    }

    @Override
    public Mono<Bootcamp> save(Bootcamp bootcamp) {
        return databaseClient.sql("""
                INSERT INTO bootcamps (nombre, descripcion, fecha_lanzamiento, duracion)
                VALUES (:nombre, :descripcion, :fechaLanzamiento, :duracion)
                """)
                .bind("nombre", bootcamp.getNombre())
                .bind("descripcion", bootcamp.getDescripcion())
                .bind("fechaLanzamiento", bootcamp.getFechaLanzamiento())
                .bind("duracion", bootcamp.getDuracion())
                .filter((statement, executeFunction) -> statement.returnGeneratedValues("id").execute())
                .map((row, metadata) -> row.get("id", Long.class))
                .one()
                .flatMap(bootcampId -> {
                    return Flux.fromIterable(bootcamp.getCapacidades())
                            .flatMap(cap -> databaseClient.sql("""
                                    INSERT INTO bootcamp_capacidad (bootcamp_id, capacidad_id)
                                    VALUES (:bootcampId, :capacidadId)
                                    """)
                                    .bind("bootcampId", bootcampId)
                                    .bind("capacidadId", cap.getId())
                                    .then())
                            .then(Mono.just(bootcamp.withId(bootcampId)));
                });
    }

    @Override
    public Flux<Bootcamp> findAll(int page, int size, String orderBy, String direction) {
        String orderField = "nombre".equals(orderBy) ? "nombre" : "cap_count";
        String sql = String.format("""
                SELECT b.id, b.nombre, b.descripcion, b.fecha_lanzamiento, b.duracion, COUNT(bc.capacidad_id) as cap_count
                FROM bootcamps b
                LEFT JOIN bootcamp_capacidad bc ON b.id = bc.bootcamp_id
                GROUP BY b.id, b.nombre, b.descripcion, b.fecha_lanzamiento, b.duracion
                ORDER BY %s %s
                LIMIT :limit OFFSET :offset
                """, orderField, direction);

        return databaseClient.sql(sql)
                .bind("limit", size)
                .bind("offset", page * size)
                .map((row, metadata) -> mapRowToBootcampSummary(row))
                .all()
                .flatMap(this::enrichWithCapacidades);
    }

    @Override
    public Mono<Long> countTotal() {
        return databaseClient.sql("SELECT COUNT(*) as total FROM bootcamps")
                .map((row, metadata) -> row.get("total", Long.class))
                .one()
                .defaultIfEmpty(0L);
    }

    @Override
    public Mono<Void> deleteById(Long id) {
        return databaseClient.sql("DELETE FROM bootcamp_capacidad WHERE bootcamp_id = :id")
                .bind("id", id)
                .then()
                .then(databaseClient.sql("DELETE FROM bootcamps WHERE id = :id")
                        .bind("id", id)
                        .then());
    }

    @Override
    public Mono<Boolean> existsById(Long id) {
        return databaseClient.sql("SELECT EXISTS (SELECT 1 FROM bootcamps WHERE id = :id)")
                .bind("id", id)
                .map((row, metadata) -> {
                    Object value = row.get(0);
                    if (value instanceof Boolean) return (Boolean) value;
                    if (value instanceof Number) return ((Number) value).intValue() == 1;
                    return false;
                })
                .one()
                .defaultIfEmpty(false);
    }

    @Override
    public Mono<Bootcamp> findById(Long id) {
        return databaseClient.sql("""
            SELECT b.id, b.nombre, b.descripcion, b.fecha_lanzamiento, b.duracion
            FROM bootcamps b
            WHERE b.id = :id
            """)
                .bind("id", id)
                .map((row, metadata) -> mapRowToBootcampSummary(row))
                .one()
                .flatMap(this::enrichWithCapacidades);
    }

    private Bootcamp mapRowToBootcampSummary(Row row) {
        return Bootcamp.newBuilder()
                .id(row.get("id", Long.class))
                .nombre(row.get("nombre", String.class))
                .descripcion(row.get("descripcion", String.class))
                .fechaLanzamiento(row.get("fecha_lanzamiento", LocalDate.class))
                .duracion(row.get("duracion", Integer.class))
                .build();
    }

    private Mono<Bootcamp> enrichWithCapacidades(Bootcamp bootcamp) {
        return databaseClient.sql("""
                SELECT capacidad_id
                FROM bootcamp_capacidad
                WHERE bootcamp_id = :bootcampId
                """)
                .bind("bootcampId", bootcamp.getId())
                .map((row, metadata) -> row.get("capacidad_id", Long.class))
                .all()
                .collectList()
                .flatMap(capacidadIds -> {
                    if (capacidadIds.isEmpty()) {
                        bootcamp.setCapacidades(Set.of());
                        return Mono.just(bootcamp);
                    }
                    return capacidadClient.obtenerCapacidadesPorIds(Set.copyOf(capacidadIds))
                        .collect(Collectors.toSet())
                        .map(capacidades -> {
                            bootcamp.setCapacidades(capacidades);
                            return bootcamp;
                        });
                });
    }
}
