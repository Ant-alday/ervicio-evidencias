package com.ayuntamiento.servicio_evidencias.dto;

import lombok.*;

/**
 * DTO que representa la respuesta de MS2 al consultar una incidencia.
 * Incluye el estado actual y el personalId asignado.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HistorialEstadoResponseDTO {

    private Long   id;
    private String titulo;
    private String descripcion;
    private String estado;       // REPORTADO, EN_PROCESO, RESUELTO, CERRADO
    private Long   personalId;   // ID del personal asignado a la incidencia
    private Long   usuarioId;
    private Long   departamentoId;
}