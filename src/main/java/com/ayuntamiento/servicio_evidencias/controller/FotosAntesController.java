package com.ayuntamiento.servicio_evidencias.controller;

import com.ayuntamiento.servicio_evidencias.dto.FotosAntesDTO;
import com.ayuntamiento.servicio_evidencias.service.FotosAntesService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/evidencias/fotos-antes")
@RequiredArgsConstructor
public class FotosAntesController {

    private final FotosAntesService fotosAntesService;

    // ── Consultas — ADMIN, SISTEMA y EMPLEADO pueden leer ────────
    // SISTEMA permite que MS2 u otros microservicios consulten estas fotos.

    @PreAuthorize("hasRole('ADMIN') or hasRole('SISTEMA') or hasRole('EMPLEADO')")
    @GetMapping
    public ResponseEntity<List<FotosAntesDTO>> findAll() {
        return ResponseEntity.ok(fotosAntesService.findAll());
    }

    @PreAuthorize("hasRole('ADMIN') or hasRole('SISTEMA') or hasRole('EMPLEADO')")
    @GetMapping("/{folio}")
    public ResponseEntity<FotosAntesDTO> findByFolio(@PathVariable String folio) {
        return ResponseEntity.ok(fotosAntesService.findByFolio(folio));
    }

    @PreAuthorize("hasRole('ADMIN') or hasRole('SISTEMA') or hasRole('EMPLEADO')")
    @GetMapping("/historial/{idHistorialEstado}")
    public ResponseEntity<List<FotosAntesDTO>> findByHistorial(
            @PathVariable Long idHistorialEstado) {
        return ResponseEntity.ok(
                fotosAntesService.findByHistorialEstado(idHistorialEstado));
    }

    @PreAuthorize("hasRole('ADMIN') or hasRole('SISTEMA')")
    @GetMapping("/fecha")
    public ResponseEntity<List<FotosAntesDTO>> findByFechaEntre(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fin) {
        return ResponseEntity.ok(fotosAntesService.findByFechaEntre(inicio, fin));
    }

    @PreAuthorize("hasRole('ADMIN') or hasRole('SISTEMA')")
    @GetMapping("/desde")
    public ResponseEntity<List<FotosAntesDTO>> findByFechaDesde(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fecha) {
        return ResponseEntity.ok(fotosAntesService.findByFechaDesde(fecha));
    }

    // ── Escritura — ADMIN y EMPLEADO pueden subir fotos ──────────
    // El CIUDADANO sube la foto cuando reporta la incidencia (validación
    // de estado REPORTADO se hace en el servicio, no en el rol).
    // EMPLEADO también puede subir si la lógica del negocio lo permite.

    @PreAuthorize("hasRole('ADMIN') or hasRole('EMPLEADO') or hasRole('CIUDADANO')")
    @PostMapping
    public ResponseEntity<FotosAntesDTO> save(@Valid @RequestBody FotosAntesDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(fotosAntesService.save(dto));
    }

    // ── Eliminar — solo ADMIN ─────────────────────────────────────

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{folio}")
    public ResponseEntity<Void> delete(@PathVariable String folio) {
        fotosAntesService.delete(folio);
        return ResponseEntity.noContent().build();
    }
}