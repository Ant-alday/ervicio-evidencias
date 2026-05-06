package com.ayuntamiento.servicio_evidencias.service.impl;

import com.ayuntamiento.servicio_evidencias.client.HistorialEstadosClient;
import com.ayuntamiento.servicio_evidencias.dto.FotosAntesDTO;
import com.ayuntamiento.servicio_evidencias.dto.HistorialEstadoResponseDTO;
import com.ayuntamiento.servicio_evidencias.exception.ResourceNotFoundException;
import com.ayuntamiento.servicio_evidencias.mapper.FotosAntesMapper;
import com.ayuntamiento.servicio_evidencias.repository.FotosAntesRepository;
import com.ayuntamiento.servicio_evidencias.service.FotosAntesService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class FotosAntesServiceImpl implements FotosAntesService {

    private final FotosAntesRepository  fotosAntesRepository;
    private final FotosAntesMapper      fotosAntesMapper;
    private final HistorialEstadosClient historialEstadosClient;

    @Override
    @Transactional(readOnly = true)
    public List<FotosAntesDTO> findAll() {
        return fotosAntesRepository.findAll()
                .stream()
                .map(f -> {
                    // Obtener datos de la incidencia desde MS2
                    HistorialEstadoResponseDTO inc = fetchIncidencia(f.getIdHistorialEstado());
                    FotosAntesDTO dto = fotosAntesMapper.toDTO(f);
                    // Rellenar campos que vienen de MS2
                    if (inc != null) {
                        dto.setEstadoIncidencia(inc.getEstado());
                        dto.setTituloIncidencia(inc.getTitulo());
                    }
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public FotosAntesDTO findByFolio(String folio) {
        var foto = fotosAntesRepository.findById(folio)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Foto no encontrada con folio: " + folio));
        FotosAntesDTO dto = fotosAntesMapper.toDTO(foto);
        HistorialEstadoResponseDTO inc = fetchIncidencia(foto.getIdHistorialEstado());
        if (inc != null) {
            dto.setEstadoIncidencia(inc.getEstado());
            dto.setTituloIncidencia(inc.getTitulo());
        }
        return dto;
    }

    @Override
    @Transactional(readOnly = true)
    public List<FotosAntesDTO> findByHistorialEstado(Long idHistorialEstado) {
        HistorialEstadoResponseDTO inc = fetchIncidencia(idHistorialEstado);
        return fotosAntesRepository.findByIdHistorialEstado(idHistorialEstado)
                .stream()
                .map(f -> {
                    FotosAntesDTO dto = fotosAntesMapper.toDTO(f);
                    if (inc != null) {
                        dto.setEstadoIncidencia(inc.getEstado());
                        dto.setTituloIncidencia(inc.getTitulo());
                    }
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<FotosAntesDTO> findByFechaEntre(LocalDateTime inicio, LocalDateTime fin) {
        return fotosAntesRepository.findByFechaBetween(inicio, fin)
                .stream()
                .map(fotosAntesMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<FotosAntesDTO> findByFechaDesde(LocalDateTime fecha) {
        return fotosAntesRepository.findByFechaAfter(fecha)
                .stream()
                .map(fotosAntesMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public FotosAntesDTO save(FotosAntesDTO dto) {
        // Validar que la incidencia exista en MS2
        validarIncidenciaEnMS2(dto.getIdHistorialEstado());

        String folio = generarFolioSeguro();
        var saved = fotosAntesRepository.save(fotosAntesMapper.toModel(dto, folio));
        return fotosAntesMapper.toDTO(saved);
    }

    @Override
    public void delete(String folio) {
        if (!fotosAntesRepository.existsById(folio))
            throw new ResourceNotFoundException("Foto no encontrada con folio: " + folio);
        fotosAntesRepository.deleteById(folio);
    }

    // ── Generación de folio sin colisiones ──────────────────────
    private String generarFolioSeguro() {
        int anio = LocalDate.now().getYear();
        String ultimoFolio = fotosAntesRepository
                .findUltimoFolioDelAnio(anio)
                .orElse(null);

        long siguiente;
        if (ultimoFolio == null) {
            siguiente = 1;
        } else {
            String[] partes = ultimoFolio.split("-");
            siguiente = Long.parseLong(partes[partes.length - 1]) + 1;
        }

        String folio = String.format("ANT-%d-%05d", anio, siguiente);
        while (fotosAntesRepository.existsById(folio)) {
            siguiente++;
            folio = String.format("ANT-%d-%05d", anio, siguiente);
        }
        return folio;
    }

    // ── Consulta a MS2 con manejo robusto de errores ────────────
    private HistorialEstadoResponseDTO fetchIncidencia(Long id) {
        try {
            return historialEstadosClient.getIncidenciaById(id);
        } catch (Exception e) {
            log.warn("No se pudo obtener la incidencia {} de MS2: {}", id, e.getMessage());
            return null;
        }
    }

    private void validarIncidenciaEnMS2(Long incidenciaId) {
        try {
            HistorialEstadoResponseDTO inc = historialEstadosClient.getIncidenciaById(incidenciaId);
            if (inc == null)
                throw new ResourceNotFoundException(
                    "No existe la incidencia con id: " + incidenciaId + " en MS2.");
        } catch (ResourceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error al conectar con MS2: {}", e.getMessage());
            throw new RuntimeException(
                "No se pudo conectar con MS2. Verifica que el servicio de Incidencias esté corriendo.");
        }
    }
}