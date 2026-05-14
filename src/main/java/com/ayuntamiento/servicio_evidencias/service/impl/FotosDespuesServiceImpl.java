package com.ayuntamiento.servicio_evidencias.service.impl;

import com.ayuntamiento.servicio_evidencias.client.GestionClient;
import com.ayuntamiento.servicio_evidencias.client.HistorialEstadosClient;
import com.ayuntamiento.servicio_evidencias.dto.FotosDespuesDTO;
import com.ayuntamiento.servicio_evidencias.dto.HistorialEstadoResponseDTO;
import com.ayuntamiento.servicio_evidencias.dto.PersonalResponseDTO;
import com.ayuntamiento.servicio_evidencias.exception.ResourceNotFoundException;
import com.ayuntamiento.servicio_evidencias.mapper.FotosDespuesMapper;
import com.ayuntamiento.servicio_evidencias.repository.FotosDespuesRepository;
import com.ayuntamiento.servicio_evidencias.service.FotosDespuesService;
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
public class FotosDespuesServiceImpl implements FotosDespuesService {

    private final FotosDespuesRepository  fotosDespuesRepository;
    private final FotosDespuesMapper      fotosDespuesMapper;
    private final HistorialEstadosClient  historialEstadosClient;
    private final GestionClient           gestionClient;

    @Override
    @Transactional(readOnly = true)
    public List<FotosDespuesDTO> findAll() {
        return fotosDespuesRepository.findAll()
                .stream()
                .map(foto -> {
                    FotosDespuesDTO dto = fotosDespuesMapper.toDTO(foto);
                    enrichDTO(dto); // ✅ CORREGIDO: enriquecer con datos de MS2 y MS3
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public FotosDespuesDTO findByFolio(String folio) {
        var foto = fotosDespuesRepository.findById(folio)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Foto no encontrada con folio: " + folio));
        FotosDespuesDTO dto = fotosDespuesMapper.toDTO(foto);
        enrichDTO(dto); // ✅ CORREGIDO: enriquecer también en findByFolio
        return dto;
    }

    @Override
    @Transactional(readOnly = true)
    public List<FotosDespuesDTO> findByHistorialEstado(Long idHistorialEstado) {
        return fotosDespuesRepository.findByIdHistorialEstado(idHistorialEstado)
                .stream()
                .map(foto -> {
                    FotosDespuesDTO dto = fotosDespuesMapper.toDTO(foto);
                    enrichDTO(dto);
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<FotosDespuesDTO> findByFechaEntre(LocalDateTime inicio, LocalDateTime fin) {
        return fotosDespuesRepository.findByFechaBetween(inicio, fin)
                .stream()
                .map(foto -> {
                    FotosDespuesDTO dto = fotosDespuesMapper.toDTO(foto);
                    enrichDTO(dto);
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<FotosDespuesDTO> findByFechaDesde(LocalDateTime fecha) {
        return fotosDespuesRepository.findByFechaAfter(fecha)
                .stream()
                .map(foto -> {
                    FotosDespuesDTO dto = fotosDespuesMapper.toDTO(foto);
                    enrichDTO(dto);
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Override
    public FotosDespuesDTO save(FotosDespuesDTO dto) {
        // 1. Validar incidencia en MS2
        HistorialEstadoResponseDTO incidencia =
                fetchIncidenciaOrThrow(dto.getIdHistorialEstado());

        // 2. Validar estado RESUELTO
        if (!"RESUELTO".equalsIgnoreCase(incidencia.getEstado())) {
            throw new IllegalArgumentException(
                "Solo se pueden subir fotos de solución cuando " +
                "la incidencia está en estado RESUELTO. " +
                "Estado actual: " + incidencia.getEstado());
        }

        // 3. Validar personal asignado
        if (!dto.getPersonalId().equals(incidencia.getPersonalId())) {
            throw new IllegalArgumentException(
                "Solo el personal asignado a la incidencia puede subir " +
                "la foto de solución. " +
                "Personal asignado: " + incidencia.getPersonalId() +
                ", Personal que intenta subir: " + dto.getPersonalId());
        }

        // 4. Generar folio sin colision
        String folio = generarFolioSeguro();

        var saved = fotosDespuesRepository.save(
                fotosDespuesMapper.toModel(dto, folio));
        FotosDespuesDTO resultado = fotosDespuesMapper.toDTO(saved);
        enrichDTO(resultado);
        return resultado;
    }

    @Override
    public void delete(String folio) {
        if (!fotosDespuesRepository.existsById(folio))
            throw new ResourceNotFoundException(
                    "Foto no encontrada con folio: " + folio);
        fotosDespuesRepository.deleteById(folio);
    }

    // ── Metodo de enriquecimiento ─────────────────────────────────

    /**
     * Enriquece el DTO con datos de MS2 (estado, titulo de incidencia)
     * y MS3 (nombre del personal). Si alguno falla, deja el campo en null
     * sin romper la respuesta.
     */
    private void enrichDTO(FotosDespuesDTO dto) {
        if (dto.getIdHistorialEstado() == null) return;

        try {
            HistorialEstadoResponseDTO historial =
                    historialEstadosClient.getIncidenciaById(dto.getIdHistorialEstado());

            if (historial != null) {
                dto.setEstadoIncidencia(historial.getEstado());
                dto.setTituloIncidencia(historial.getTitulo());
                dto.setPersonalId(historial.getPersonalId());

                // Enriquecer nombre del personal desde MS3
                if (historial.getPersonalId() != null) {
                    PersonalResponseDTO personal = fetchPersonal(historial.getPersonalId());
                    if (personal != null) {
                        dto.setNombrePersonal(personal.getNombre());
                    }
                }
            }
        } catch (Exception e) {
            log.warn("⚠️ No se pudo enriquecer FotosDespues folio={} desde MS2/MS3: {}",
                    dto.getFolioSolucion(), e.getMessage());
        }
    }

    // ── Metodos auxiliares ────────────────────────────────────────

    private String generarFolioSeguro() {
        int anio = LocalDate.now().getYear();
        String ultimoFolio = fotosDespuesRepository
                .findUltimoFolioDelAnio(anio)
                .orElse(null);
        long siguiente;
        if (ultimoFolio == null) {
            siguiente = 1;
        } else {
            String[] partes = ultimoFolio.split("-");
            siguiente = Long.parseLong(partes[partes.length - 1]) + 1;
        }
        String folio = String.format("SOL-%d-%05d", anio, siguiente);
        while (fotosDespuesRepository.existsById(folio)) {
            siguiente++;
            folio = String.format("SOL-%d-%05d", anio, siguiente);
        }
        return folio;
    }

    private HistorialEstadoResponseDTO fetchIncidenciaOrThrow(Long id) {
        try {
            HistorialEstadoResponseDTO inc =
                    historialEstadosClient.getIncidenciaById(id);
            if (inc == null)
                throw new ResourceNotFoundException(
                    "No existe la incidencia con id: " + id + " en MS2.");
            return inc;
        } catch (ResourceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error al conectar con MS2: {}", e.getMessage());
            throw new RuntimeException(
                "No se pudo conectar con MS2. Verifica que Incidencias esté corriendo.");
        }
    }

    private PersonalResponseDTO fetchPersonal(Long personalId) {
        try {
            return gestionClient.getPersonalById(personalId);
        } catch (Exception e) {
            log.warn("No se pudo obtener personal {} de MS3: {}", personalId, e.getMessage());
            return null;
        }
    }
}