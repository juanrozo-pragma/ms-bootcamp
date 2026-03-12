package com.reto.reactivo.domain.model;

import lombok.*;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@Builder(builderMethodName = "newBuilder")
public class Bootcamp {

    private Long id;
    private String nombre;
    private String descripcion;
    private LocalDate fechaLanzamiento;
    private Integer duracion; // en días, semanas, etc. — según tu definición
    private Set<CapacidadRef> capacidades;

    public Bootcamp(Long id, String nombre, String descripcion, LocalDate fechaLanzamiento, Integer duracion, Set<CapacidadRef> capacidades) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del bootcamp es obligatorio");
        }
        if (fechaLanzamiento == null) {
            throw new IllegalArgumentException("La fecha de lanzamiento es obligatoria");
        }
        if (duracion == null || duracion <= 0) {
            throw new IllegalArgumentException("La duración debe ser mayor a 0");
        }

        this.id = id;
        this.nombre = nombre.trim();
        this.descripcion = descripcion != null ? descripcion.trim() : null;
        this.fechaLanzamiento = fechaLanzamiento;
        this.duracion = duracion;
        this.capacidades = capacidades != null ? new HashSet<>(capacidades) : new HashSet<>();

        validarCantidadCapacidades();
    }

    // Constructor privado para uso interno (sin validación)
    private Bootcamp(Long id, String nombre, String descripcion, LocalDate fechaLanzamiento, Integer duracion) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.fechaLanzamiento = fechaLanzamiento;
        this.duracion = duracion;
        this.capacidades = new HashSet<>();
    }

    private void validarCantidadCapacidades() {
        if (capacidades.isEmpty()) {
            throw new IllegalArgumentException("Un bootcamp debe tener al menos 1 capacidad asociada");
        }
        if (capacidades.size() > 4) {
            throw new IllegalArgumentException("Un bootcamp no puede tener más de 4 capacidades asociadas");
        }
    }

    public Bootcamp withId(Long newId) {
        return new Bootcamp(newId, nombre, descripcion, fechaLanzamiento, duracion, capacidades);
    }

    public static class BootcampBuilder {
        public Bootcamp build() {
            // Si capacidades es null, crea bootcamp sin validación (para consultas)
            if (capacidades == null) {
                return new Bootcamp(id, nombre, descripcion, fechaLanzamiento, duracion);
            }
            return new Bootcamp(id, nombre, descripcion, fechaLanzamiento, duracion, capacidades);
        }
    }
}
