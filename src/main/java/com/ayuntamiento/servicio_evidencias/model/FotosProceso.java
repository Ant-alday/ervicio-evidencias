package com.ayuntamiento.servicio_evidencias.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * Guarda la foto de cuando el personal ya esta trabajando en la incidencia.
 * Es opcional: si el personal no sube esta foto, la incidencia
 * sigue su ciclo normal sin ningun bloqueo.
 * La incidencia debe estar en estado EN_PROCESO para poder subirla
 * y solo el personal asignado puede hacerlo.
 */
@Entity
@Table(name = "fotos_proceso")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FotosProceso {

    @Id
    @Column(name = "folio_proceso", length = 50)
    private String folioProceso;     // Ej: PROC-2026-00001

    @Column(name = "id_historial_estado", nullable = false)
    private Long idHistorialEstado;

    @Column(nullable = false, length = 500)
    private String url;

    @Column(nullable = false)
    private LocalDateTime fecha;
}