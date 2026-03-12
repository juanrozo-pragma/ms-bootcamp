package com.reto.reactivo.infrastructure.dto;

import lombok.Data;
import java.util.Set;

@Data
public class CapacidadDetalleDto {
    private Long id;
    private String nombre;
    private String descripcion;
    private Set<TecnologiaSimpleDto> tecnologias;
}
