package com.ayuntamiento.servicio_evidencias.service;

import com.ayuntamiento.servicio_evidencias.dto.FotosDespuesDTO;
import java.time.LocalDateTime;
import java.util.List;

public interface FotosDespuesService {
    List<FotosDespuesDTO> findAll();
    FotosDespuesDTO findByFolio(String folio);
    List<FotosDespuesDTO> findByHistorialEstado(Long idHistorialEstado);
    List<FotosDespuesDTO> findByFechaEntre(LocalDateTime inicio, LocalDateTime fin);
    List<FotosDespuesDTO> findByFechaDesde(LocalDateTime fecha);
    FotosDespuesDTO save(FotosDespuesDTO dto);
    void delete(String folio);
}