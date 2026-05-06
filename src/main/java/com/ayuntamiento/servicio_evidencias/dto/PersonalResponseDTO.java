package com.ayuntamiento.servicio_evidencias.dto;

import lombok.*;

/**
 * DTO que representa la respuesta de MS3 al consultar un personal.
 * Solo los campos que MS5 necesita para validar quien sube la foto.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PersonalResponseDTO {

    private Long    id;
    private Long    usuarioId;
    private String  nombre;
    private String  email;
    private String  puestoNombre;
    private String  cuadrillaNombre;
    private String  departamentoNombre;
    private Boolean disponible;
}