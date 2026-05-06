package com.ayuntamiento.servicio_evidencias.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "fotos_antes")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FotosAntes {

    @Id
    @Column(name = "folio_antes", length = 50)
    private String folioAntes;

    /**
     * Referencia al ID del registro en historial_estados de MS2.
     * Reemplaza a id_incidencia porque ahora la foto se vincula
     * a un momento especifico del ciclo de vida de la incidencia,
     * no a la incidencia en general.
     */
    @Column(name = "id_historial_estado", nullable = false)
    private Long idHistorialEstado;

    @Column(nullable = false, length = 500)
    private String url;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime fecha;
}