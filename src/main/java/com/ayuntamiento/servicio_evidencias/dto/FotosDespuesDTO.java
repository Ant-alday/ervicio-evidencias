package com.ayuntamiento.servicio_evidencias.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FotosDespuesDTO {

    private String folioSolucion;    // generado automaticamente

    /**
     * ID de la incidencia en MS2.
     * La incidencia DEBE estar en estado RESUELTO para poder subir la foto.
     */
    @NotNull(message = "El idHistorialEstado es obligatorio")
    private Long idHistorialEstado;

    /**
     * ID del personal (de MS3) que sube la foto de solucion.
     * Debe coincidir con el personalId asignado a la incidencia en MS2.
     */
    @NotNull(message = "El personalId es obligatorio")
    private Long personalId;

    @NotBlank(message = "La URL no puede estar vacia")
    @Size(max = 500)
    private String url;

    private LocalDateTime fecha;     // solo en respuesta

    // Campos informativos (solo en respuesta)
    private String estadoIncidencia;
    private String tituloIncidencia;
    private String nombrePersonal;
}