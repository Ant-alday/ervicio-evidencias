package com.ayuntamiento.servicio_evidencias.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FotosAntesDTO {

    private String folioAntes;       // generado automaticamente

    /**
     * ID de la incidencia en MS2.
     * La incidencia DEBE estar en estado REPORTADO para poder subir la foto.
     */
    @NotNull(message = "El idHistorialEstado es obligatorio")
    private Long idHistorialEstado;

    @NotBlank(message = "La URL no puede estar vacia")
    @Size(max = 500)
    private String url;

    private LocalDateTime fecha;     // solo en respuesta

    // Campos informativos (solo en respuesta)
    private String estadoIncidencia;
    private String tituloIncidencia;
}