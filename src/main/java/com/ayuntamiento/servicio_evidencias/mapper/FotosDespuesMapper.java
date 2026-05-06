package com.ayuntamiento.servicio_evidencias.mapper;

import com.ayuntamiento.servicio_evidencias.dto.FotosDespuesDTO;
import com.ayuntamiento.servicio_evidencias.dto.HistorialEstadoResponseDTO;
import com.ayuntamiento.servicio_evidencias.dto.PersonalResponseDTO;
import com.ayuntamiento.servicio_evidencias.model.FotosDespues;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;

@Component
public class FotosDespuesMapper {

    public FotosDespuesDTO toDTO(FotosDespues model,
                                 HistorialEstadoResponseDTO incidencia,
                                 PersonalResponseDTO personal) {
        if (model == null) return null;
        FotosDespuesDTO dto = FotosDespuesDTO.builder()
                .folioSolucion(model.getFolioSolucion())
                .idHistorialEstado(model.getIdHistorialEstado())
                .url(model.getUrl())
                .fecha(model.getFecha())
                .build();
        if (incidencia != null) {
            dto.setEstadoIncidencia(incidencia.getEstado());
            dto.setTituloIncidencia(incidencia.getTitulo());
        }
        if (personal != null) {
            dto.setNombrePersonal(personal.getNombre());
            dto.setPersonalId(personal.getId());
        }
        return dto;
    }

    public FotosDespuesDTO toDTO(FotosDespues model) {
        return toDTO(model, null, null);
    }

    public FotosDespues toModel(FotosDespuesDTO dto, String folioGenerado) {
        if (dto == null) return null;
        return FotosDespues.builder()
                .folioSolucion(folioGenerado)
                .idHistorialEstado(dto.getIdHistorialEstado())
                .url(dto.getUrl())
                .fecha(LocalDateTime.now())
                .build();
    }
}