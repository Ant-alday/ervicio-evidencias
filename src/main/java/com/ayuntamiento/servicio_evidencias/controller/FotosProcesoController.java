package com.ayuntamiento.servicio_evidencias.controller;

import com.ayuntamiento.servicio_evidencias.dto.FotosProcesoDTO;
import com.ayuntamiento.servicio_evidencias.service.FotosProcesoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/evidencias/fotos-proceso")
@RequiredArgsConstructor
public class FotosProcesoController {

    private final FotosProcesoService fotosProcesoService;

    @GetMapping
    public ResponseEntity<List<FotosProcesoDTO>> findAll() {
        return ResponseEntity.ok(fotosProcesoService.findAll());
    }

    @GetMapping("/{folio}")
    public ResponseEntity<FotosProcesoDTO> findByFolio(@PathVariable String folio) {
        return ResponseEntity.ok(fotosProcesoService.findByFolio(folio));
    }

    /**
     * Busca fotos de proceso por ID de incidencia.
     * GET /api/evidencias/fotos-proceso/historial/1
     */
    @GetMapping("/historial/{idHistorialEstado}")
    public ResponseEntity<List<FotosProcesoDTO>> findByHistorial(
            @PathVariable Long idHistorialEstado) {
        return ResponseEntity.ok(
                fotosProcesoService.findByHistorialEstado(idHistorialEstado));
    }

    /**
     * Busca por rango de fechas.
     * GET /api/evidencias/fotos-proceso/fecha?inicio=2026-04-01T00:00:00&fin=2026-04-30T23:59:59
     */
    @GetMapping("/fecha")
    public ResponseEntity<List<FotosProcesoDTO>> findByFechaEntre(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fin) {
        return ResponseEntity.ok(fotosProcesoService.findByFechaEntre(inicio, fin));
    }

    /**
     * Busca desde una fecha.
     * GET /api/evidencias/fotos-proceso/desde?fecha=2026-04-20T00:00:00
     */
    @GetMapping("/desde")
    public ResponseEntity<List<FotosProcesoDTO>> findByFechaDesde(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fecha) {
        return ResponseEntity.ok(fotosProcesoService.findByFechaDesde(fecha));
    }

    /**
     * Sube una foto de proceso. ES OPCIONAL.
     * La incidencia DEBE estar en estado EN_PROCESO.
     * Solo el personal asignado puede subirla.
     *
     * Body:
     * {
     *   "idHistorialEstado": 1,
     *   "personalId": 6,
     *   "url": "http://servidor/imagenes/proceso/bache-trabajando.jpg"
     * }
     */
    @PostMapping
    public ResponseEntity<FotosProcesoDTO> save(@Valid @RequestBody FotosProcesoDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(fotosProcesoService.save(dto));
    }

    @DeleteMapping("/{folio}")
    public ResponseEntity<Void> delete(@PathVariable String folio) {
        fotosProcesoService.delete(folio);
        return ResponseEntity.noContent().build();
    }
}