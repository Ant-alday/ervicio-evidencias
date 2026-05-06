package com.ayuntamiento.servicio_evidencias.repository;

import com.ayuntamiento.servicio_evidencias.model.FotosProceso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface FotosProcesoRepository extends JpaRepository<FotosProceso, String> {

    List<FotosProceso> findByIdHistorialEstado(Long idHistorialEstado);
    List<FotosProceso> findByFechaBetween(LocalDateTime inicio, LocalDateTime fin);
    List<FotosProceso> findByFechaAfter(LocalDateTime fecha);

    @Query("SELECT f.folioProceso FROM FotosProceso f " +
           "WHERE f.folioProceso LIKE CONCAT('PROC-', :anio, '-%') " +
           "ORDER BY f.folioProceso DESC LIMIT 1")
    Optional<String> findUltimoFolioDelAnio(int anio);
}