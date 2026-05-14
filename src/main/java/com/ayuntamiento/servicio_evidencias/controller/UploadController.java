package com.ayuntamiento.servicio_evidencias.controller;

import com.ayuntamiento.servicio_evidencias.service.ImgBBService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.Map;

@RestController
@RequestMapping("/api/evidencias")
public class UploadController {

    private final ImgBBService imgBBService;

    public UploadController(ImgBBService imgBBService) {
        this.imgBBService = imgBBService;
    }

    /**
     * POST /api/evidencias/upload-imagen
     *
     * Sube una imagen a ImgBB desde el backend y devuelve la URL pública.
     * La API key nunca sale del servidor.
     *
     * Quién puede usarlo:
     *   ADMIN    — administrador del sistema
     *   EMPLEADO — para subir fotos de proceso y solución
     *   CIUDADANO — para subir la foto al reportar una incidencia
     */
    @PreAuthorize("hasRole('ADMIN') or hasRole('EMPLEADO') or hasRole('CIUDADANO')")
    @PostMapping("/upload-imagen")
    public ResponseEntity<?> uploadImagen(
            @RequestParam("archivo") MultipartFile archivo,
            @RequestParam(value = "carpeta", defaultValue = "evidencias") String carpeta) {

        if (archivo == null || archivo.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "No se recibió ningún archivo."));
        }

        String contentType = archivo.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "El archivo debe ser una imagen (jpg, png, webp)."));
        }

        if (archivo.getSize() > 10 * 1024 * 1024) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "La imagen no puede pesar más de 10 MB."));
        }

        try {
            String urlPublica = imgBBService.subirImagen(archivo, carpeta);
            return ResponseEntity.ok(Map.of("url", urlPublica));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "No se pudo subir la imagen: " + e.getMessage()));
        }
    }
}