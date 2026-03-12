package com.reto.reactivo.infrastructure.dto;

import com.reto.reactivo.domain.model.CapacidadRef;
import lombok.Data;

import java.time.LocalDate;
import java.util.Set;

@Data
public class BootcampResponse {
    private Long id;
    private String nombre;
    private String descripcion;
    private LocalDate fechaLanzamiento;
    private Integer duracion;
    private Set<CapacidadRef> capacidades;
}
