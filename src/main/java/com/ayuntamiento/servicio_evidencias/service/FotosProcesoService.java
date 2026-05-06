package com.ayuntamiento.servicio_evidencias.service;

import com.ayuntamiento.servicio_evidencias.dto.FotosProcesoDTO;
import java.time.LocalDateTime;
import java.util.List;

public interface FotosProcesoService {
    List<FotosProcesoDTO> findAll();
    FotosProcesoDTO findByFolio(String folio);
    List<FotosProcesoDTO> findByHistorialEstado(Long idHistorialEstado);
    List<FotosProcesoDTO> findByFechaEntre(LocalDateTime inicio, LocalDateTime fin);
    List<FotosProcesoDTO> findByFechaDesde(LocalDateTime fecha);
    FotosProcesoDTO save(FotosProcesoDTO dto);
    void delete(String folio);
}