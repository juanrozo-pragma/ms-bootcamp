package com.reto.reactivo.infrastructure.dto;

import java.util.List;

public class PagedCapacidadResponse {
    private List<CapacidadDetalleDto> content;
    public List<CapacidadDetalleDto> getContent() { return content; }
    public void setContent(List<CapacidadDetalleDto> content) { this.content = content; }
}
