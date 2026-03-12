package com.reto.reactivo.infrastructure.dto;

import lombok.Data;

import java.time.LocalDate;
import java.util.Set;

@Data
public class BootcampRequest {
    private String nombre;
    private String descripcion;
    private LocalDate fechaLanzamiento;
    private Integer duracion;
    private Set<Long> capacidadIds;
}
