package com.ayuntamiento.servicio_evidencias.repository;

import com.ayuntamiento.servicio_evidencias.model.FotosAntes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface FotosAntesRepository extends JpaRepository<FotosAntes, String> {

    List<FotosAntes> findByIdHistorialEstado(Long idHistorialEstado);
    List<FotosAntes> findByFechaBetween(LocalDateTime inicio, LocalDateTime fin);
    List<FotosAntes> findByFechaAfter(LocalDateTime fecha);

    /**
     * Obtiene el folio mas alto registrado para el año actual.
     * Usado para generar el siguiente folio sin colisiones aunque
     * se hayan eliminado registros anteriores.
     *
     * Ejemplo: si existen ANT-2026-00001 y ANT-2026-00003,
     * devuelve "ANT-2026-00003" para que el siguiente sea 00004.
     */
    @Query("SELECT f.folioAntes FROM FotosAntes f " +
           "WHERE f.folioAntes LIKE CONCAT('ANT-', :anio, '-%') " +
           "ORDER BY f.folioAntes DESC LIMIT 1")
    Optional<String> findUltimoFolioDelAnio(int anio);
}