package com.ayuntamiento.servicio_evidencias.mapper;

import com.ayuntamiento.servicio_evidencias.dto.FotosProcesoDTO;
import com.ayuntamiento.servicio_evidencias.dto.HistorialEstadoResponseDTO;
import com.ayuntamiento.servicio_evidencias.dto.PersonalResponseDTO;
import com.ayuntamiento.servicio_evidencias.model.FotosProceso;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;

@Component
public class FotosProcesoMapper {

    public FotosProcesoDTO toDTO(FotosProceso model,
                                  HistorialEstadoResponseDTO incidencia,
                                  PersonalResponseDTO personal) {
        if (model == null) return null;

        FotosProcesoDTO dto = FotosProcesoDTO.builder()
                .folioProceso(model.getFolioProceso())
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

    public FotosProcesoDTO toDTO(FotosProceso model) {
        return toDTO(model, null, null);
    }

    public FotosProceso toModel(FotosProcesoDTO dto, String folioGenerado) {
        if (dto == null) return null;
        return FotosProceso.builder()
                .folioProceso(folioGenerado)
                .idHistorialEstado(dto.getIdHistorialEstado())
                .url(dto.getUrl())
                .fecha(LocalDateTime.now())
                .build();
    }
}