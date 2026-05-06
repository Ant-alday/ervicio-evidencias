package com.ayuntamiento.servicio_evidencias.repository;

import com.ayuntamiento.servicio_evidencias.model.FotosDespues;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface FotosDespuesRepository extends JpaRepository<FotosDespues, String> {

    List<FotosDespues> findByIdHistorialEstado(Long idHistorialEstado);
    List<FotosDespues> findByFechaBetween(LocalDateTime inicio, LocalDateTime fin);
    List<FotosDespues> findByFechaAfter(LocalDateTime fecha);

    @Query("SELECT f.folioSolucion FROM FotosDespues f " +
           "WHERE f.folioSolucion LIKE CONCAT('SOL-', :anio, '-%') " +
           "ORDER BY f.folioSolucion DESC LIMIT 1")
    Optional<String> findUltimoFolioDelAnio(int anio);
}