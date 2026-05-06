package com.ayuntamiento.servicio_evidencias.service;

import com.ayuntamiento.servicio_evidencias.dto.FotosAntesDTO;
import java.time.LocalDateTime;
import java.util.List;

public interface FotosAntesService {
    List<FotosAntesDTO> findAll();
    FotosAntesDTO findByFolio(String folio);
    List<FotosAntesDTO> findByHistorialEstado(Long idHistorialEstado);
    List<FotosAntesDTO> findByFechaEntre(LocalDateTime inicio, LocalDateTime fin);
    List<FotosAntesDTO> findByFechaDesde(LocalDateTime fecha);
    FotosAntesDTO save(FotosAntesDTO dto);
    void delete(String folio);
}