package com.reto.reactivo.infrastructure.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class ReporteBootcampRequest {
    private Long bootcampId;
    private String nombre;
    private String descripcion;
    private LocalDate fechaLanzamiento;
    private Integer duracion;
    private Integer cantidadCapacidades;
    private Integer cantidadTecnologias;
}
