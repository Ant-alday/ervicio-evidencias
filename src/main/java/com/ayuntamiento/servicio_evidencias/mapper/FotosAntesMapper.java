package com.ayuntamiento.servicio_evidencias.mapper;

import com.ayuntamiento.servicio_evidencias.dto.FotosAntesDTO;
import com.ayuntamiento.servicio_evidencias.dto.HistorialEstadoResponseDTO;
import com.ayuntamiento.servicio_evidencias.model.FotosAntes;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;

@Component
public class FotosAntesMapper {

    public FotosAntesDTO toDTO(FotosAntes model, HistorialEstadoResponseDTO incidencia) {
        if (model == null) return null;
        FotosAntesDTO dto = FotosAntesDTO.builder()
                .folioAntes(model.getFolioAntes())
                .idHistorialEstado(model.getIdHistorialEstado())
                .url(model.getUrl())
                .fecha(model.getFecha())
                .build();
        if (incidencia != null) {
            dto.setEstadoIncidencia(incidencia.getEstado());
            dto.setTituloIncidencia(incidencia.getTitulo());
        }
        return dto;
    }

    public FotosAntesDTO toDTO(FotosAntes model) {
        return toDTO(model, null);
    }

    public FotosAntes toModel(FotosAntesDTO dto, String folioGenerado) {
        if (dto == null) return null;
        return FotosAntes.builder()
                .folioAntes(folioGenerado)
                .idHistorialEstado(dto.getIdHistorialEstado())
                .url(dto.getUrl())
                .fecha(LocalDateTime.now())
                .build();
    }
}