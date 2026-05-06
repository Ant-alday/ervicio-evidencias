package com.ayuntamiento.servicio_evidencias.controller;

import com.ayuntamiento.servicio_evidencias.dto.FotosAntesDTO;
import com.ayuntamiento.servicio_evidencias.service.FotosAntesService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;


@RestController
@RequestMapping("/api/evidencias/fotos-antes")
@RequiredArgsConstructor
public class FotosAntesController {

    private final FotosAntesService fotosAntesService;

    @GetMapping
    public ResponseEntity<List<FotosAntesDTO>> findAll() {
        return ResponseEntity.ok(fotosAntesService.findAll());
    }

    @GetMapping("/{folio}")
    public ResponseEntity<FotosAntesDTO> findByFolio(@PathVariable String folio) {
        return ResponseEntity.ok(fotosAntesService.findByFolio(folio));
    }

    /**
     * Busca fotos por ID de incidencia.
     * GET /api/evidencias/fotos-antes/historial/1
     */
    @GetMapping("/historial/{idHistorialEstado}")
    public ResponseEntity<List<FotosAntesDTO>> findByHistorial(
            @PathVariable Long idHistorialEstado) {
        return ResponseEntity.ok(
                fotosAntesService.findByHistorialEstado(idHistorialEstado));
    }

    /**
     * Busca fotos subidas en un rango de fechas.
     * GET /api/evidencias/fotos-antes/fecha?inicio=2026-04-01T00:00:00&fin=2026-04-30T23:59:59
     */
    @GetMapping("/fecha")
    public ResponseEntity<List<FotosAntesDTO>> findByFechaEntre(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fin) {
        return ResponseEntity.ok(fotosAntesService.findByFechaEntre(inicio, fin));
    }

    /**
     * Busca fotos subidas a partir de una fecha.
     * GET /api/evidencias/fotos-antes/desde?fecha=2026-04-20T00:00:00
     */
    @GetMapping("/desde")
    public ResponseEntity<List<FotosAntesDTO>> findByFechaDesde(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fecha) {
        return ResponseEntity.ok(fotosAntesService.findByFechaDesde(fecha));
    }

    /**
     * Sube una foto del problema.
     * La incidencia DEBE estar en estado REPORTADO.
     * Body: { "idHistorialEstado": 1, "url": "..." }
     */
    @PostMapping
    public ResponseEntity<FotosAntesDTO> save(@Valid @RequestBody FotosAntesDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(fotosAntesService.save(dto));
    }

    @DeleteMapping("/{folio}")
    public ResponseEntity<Void> delete(@PathVariable String folio) {
        fotosAntesService.delete(folio);
        return ResponseEntity.noContent().build();
    }
}