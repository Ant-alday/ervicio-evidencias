package com.ayuntamiento.servicio_evidencias.client;

import com.ayuntamiento.servicio_evidencias.dto.HistorialEstadoResponseDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(
    name = "servicio-incidencias",
    url  = "${ms2.url:http://26.66.16.253:7070}"
)
public interface HistorialEstadosClient {

    /**
     * Obtiene una incidencia de MS2 por su ID.
     * Se usa para validar el estado antes de guardar la foto.
     */
    @GetMapping("/api/incidencias/{id}")
    HistorialEstadoResponseDTO getIncidenciaById(@PathVariable("id") Long id);
}