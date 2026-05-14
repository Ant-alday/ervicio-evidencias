package com.ayuntamiento.servicio_evidencias.controller;

import com.ayuntamiento.servicio_evidencias.dto.FotosProcesoDTO;
import com.ayuntamiento.servicio_evidencias.service.FotosProcesoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/evidencias/fotos-proceso")
@RequiredArgsConstructor
public class FotosProcesoController {

    private final FotosProcesoService fotosProcesoService;

    // ── Consultas — ADMIN, SISTEMA y EMPLEADO pueden leer ────────

    @PreAuthorize("hasRole('ADMIN') or hasRole('SISTEMA') or hasRole('EMPLEADO')")
    @GetMapping
    public ResponseEntity<List<FotosProcesoDTO>> findAll() {
        return ResponseEntity.ok(fotosProcesoService.findAll());
    }

    @PreAuthorize("hasRole('ADMIN') or hasRole('SISTEMA') or hasRole('EMPLEADO')")
    @GetMapping("/{folio}")
    public ResponseEntity<FotosProcesoDTO> findByFolio(@PathVariable String folio) {
        return ResponseEntity.ok(fotosProcesoService.findByFolio(folio));
    }

    @PreAuthorize("hasRole('ADMIN') or hasRole('SISTEMA') or hasRole('EMPLEADO')")
    @GetMapping("/historial/{idHistorialEstado}")
    public ResponseEntity<List<FotosProcesoDTO>> findByHistorial(
            @PathVariable Long idHistorialEstado) {
        return ResponseEntity.ok(
                fotosProcesoService.findByHistorialEstado(idHistorialEstado));
    }

    @PreAuthorize("hasRole('ADMIN') or hasRole('SISTEMA')")
    @GetMapping("/fecha")
    public ResponseEntity<List<FotosProcesoDTO>> findByFechaEntre(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fin) {
        return ResponseEntity.ok(fotosProcesoService.findByFechaEntre(inicio, fin));
    }

    @PreAuthorize("hasRole('ADMIN') or hasRole('SISTEMA')")
    @GetMapping("/desde")
    public ResponseEntity<List<FotosProcesoDTO>> findByFechaDesde(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fecha) {
        return ResponseEntity.ok(fotosProcesoService.findByFechaDesde(fecha));
    }

    // ── Escritura — EMPLEADO y ADMIN suben fotos de proceso ──────
    // La validación de que sea el personal asignado se hace en el servicio.

    @PreAuthorize("hasRole('ADMIN') or hasRole('EMPLEADO')")
    @PostMapping
    public ResponseEntity<FotosProcesoDTO> save(@Valid @RequestBody FotosProcesoDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(fotosProcesoService.save(dto));
    }

    // ── Eliminar — solo ADMIN ─────────────────────────────────────

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{folio}")
    public ResponseEntity<Void> delete(@PathVariable String folio) {
        fotosProcesoService.delete(folio);
        return ResponseEntity.noContent().build();
    }
}