package com.ayuntamiento.servicio_evidencias.controller;

import com.ayuntamiento.servicio_evidencias.dto.FotosDespuesDTO;
import com.ayuntamiento.servicio_evidencias.service.FotosDespuesService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;


@RestController
@RequestMapping("/api/evidencias/fotos-despues")
@RequiredArgsConstructor
public class FotosDespuesController {

    private final FotosDespuesService fotosDespuesService;

    @GetMapping
    public ResponseEntity<List<FotosDespuesDTO>> findAll() {
        return ResponseEntity.ok(fotosDespuesService.findAll());
    }

    @GetMapping("/{folio}")
    public ResponseEntity<FotosDespuesDTO> findByFolio(@PathVariable String folio) {
        return ResponseEntity.ok(fotosDespuesService.findByFolio(folio));
    }

    /**
     * Busca fotos por ID de incidencia.
     * GET /api/evidencias/fotos-despues/historial/1
     */
    @GetMapping("/historial/{idHistorialEstado}")
    public ResponseEntity<List<FotosDespuesDTO>> findByHistorial(
            @PathVariable Long idHistorialEstado) {
        return ResponseEntity.ok(
                fotosDespuesService.findByHistorialEstado(idHistorialEstado));
    }

    /**
     * Busca fotos subidas en un rango de fechas.
     * GET /api/evidencias/fotos-despues/fecha?inicio=2026-04-01T00:00:00&fin=2026-04-30T23:59:59
     */
    @GetMapping("/fecha")
    public ResponseEntity<List<FotosDespuesDTO>> findByFechaEntre(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fin) {
        return ResponseEntity.ok(fotosDespuesService.findByFechaEntre(inicio, fin));
    }

    /**
     * Busca fotos subidas a partir de una fecha.
     * GET /api/evidencias/fotos-despues/desde?fecha=2026-04-20T00:00:00
     */
    @GetMapping("/desde")
    public ResponseEntity<List<FotosDespuesDTO>> findByFechaDesde(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fecha) {
        return ResponseEntity.ok(fotosDespuesService.findByFechaDesde(fecha));
    }

    /**
     * Sube una foto de la solucion.
     * La incidencia DEBE estar en estado RESUELTO.
     * Solo el personal asignado a la incidencia puede subir la foto.
     *
     * Body:
     * {
     *   "idHistorialEstado": 1,
     *   "personalId": 2,
     *   "url": "..."
     * }
     */
    @PostMapping
    public ResponseEntity<FotosDespuesDTO> save(@Valid @RequestBody FotosDespuesDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(fotosDespuesService.save(dto));
    }

    @DeleteMapping("/{folio}")
    public ResponseEntity<Void> delete(@PathVariable String folio) {
        fotosDespuesService.delete(folio);
        return ResponseEntity.noContent().build();
    }
}