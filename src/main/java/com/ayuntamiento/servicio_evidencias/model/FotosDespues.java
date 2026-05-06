package com.ayuntamiento.servicio_evidencias.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "fotos_despues")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FotosDespues {

    @Id
    @Column(name = "folio_solucion", length = 50)
    private String folioSolucion;

    /**
     * Referencia al ID del registro en historial_estados de MS2.
     * Debe ser un registro con estado RESUELTO para que tenga sentido
     * semantico: la foto de despues corresponde al momento en que
     * la incidencia fue marcada como resuelta.
     */
    @Column(name = "id_historial_estado", nullable = false)
    private Long idHistorialEstado;

    @Column(nullable = false, length = 500)
    private String url;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime fecha;
}