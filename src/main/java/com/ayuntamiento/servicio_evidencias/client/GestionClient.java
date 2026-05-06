package com.ayuntamiento.servicio_evidencias.client;

import com.ayuntamiento.servicio_evidencias.dto.PersonalResponseDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(
    name = "servicio-gestion-institucional",
    url  = "${ms3.url:http://26.161.20.229:8083}"
)
public interface GestionClient {

    /**
     * Obtiene un personal de MS3 por su ID.
     * Se usa para validar que quien sube la foto de despues
     * es el personal asignado a la incidencia.
     */
    @GetMapping("/api/gestion/personal/{id}")
    PersonalResponseDTO getPersonalById(@PathVariable("id") Long id);
}