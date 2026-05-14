package com.ayuntamiento.servicio_evidencias.controller;

import com.ayuntamiento.servicio_evidencias.dto.FotosDespuesDTO;
import com.ayuntamiento.servicio_evidencias.service.FotosDespuesService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/evidencias/fotos-despues")
@RequiredArgsConstructor
public class FotosDespuesController {

    private final FotosDespuesService fotosDespuesService;

    // ── Consultas — ADMIN, SISTEMA y EMPLEADO pueden leer ────────

    @PreAuthorize("hasRole('ADMIN') or hasRole('SISTEMA') or hasRole('EMPLEADO')")
    @GetMapping
    public ResponseEntity<List<FotosDespuesDTO>> findAll() {
        return ResponseEntity.ok(fotosDespuesService.findAll());
    }

    @PreAuthorize("hasRole('ADMIN') or hasRole('SISTEMA') or hasRole('EMPLEADO')")
    @GetMapping("/{folio}")
    public ResponseEntity<FotosDespuesDTO> findByFolio(@PathVariable String folio) {
        return ResponseEntity.ok(fotosDespuesService.findByFolio(folio));
    }

    @PreAuthorize("hasRole('ADMIN') or hasRole('SISTEMA') or hasRole('EMPLEADO')")
    @GetMapping("/historial/{idHistorialEstado}")
    public ResponseEntity<List<FotosDespuesDTO>> findByHistorial(
            @PathVariable Long idHistorialEstado) {
        return ResponseEntity.ok(
                fotosDespuesService.findByHistorialEstado(idHistorialEstado));
    }

    @PreAuthorize("hasRole('ADMIN') or hasRole('SISTEMA')")
    @GetMapping("/fecha")
    public ResponseEntity<List<FotosDespuesDTO>> findByFechaEntre(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fin) {
        return ResponseEntity.ok(fotosDespuesService.findByFechaEntre(inicio, fin));
    }

    @PreAuthorize("hasRole('ADMIN') or hasRole('SISTEMA')")
    @GetMapping("/desde")
    public ResponseEntity<List<FotosDespuesDTO>> findByFechaDesde(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fecha) {
        return ResponseEntity.ok(fotosDespuesService.findByFechaDesde(fecha));
    }

    // ── Escritura — EMPLEADO y ADMIN suben fotos de solución ─────
    // La validación de que sea el personal asignado se hace en el servicio.

    @PreAuthorize("hasRole('ADMIN') or hasRole('EMPLEADO')")
    @PostMapping
    public ResponseEntity<FotosDespuesDTO> save(@Valid @RequestBody FotosDespuesDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(fotosDespuesService.save(dto));
    }

    // ── Eliminar — solo ADMIN ─────────────────────────────────────

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{folio}")
    public ResponseEntity<Void> delete(@PathVariable String folio) {
        fotosDespuesService.delete(folio);
        return ResponseEntity.noContent().build();
    }
}