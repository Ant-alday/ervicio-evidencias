package com.ayuntamiento.servicio_evidencias.service;

// ImgBBService.java
// Servicio que se encarga de subir imágenes a ImgBB desde el backend.
// La API key nunca sale del servidor.

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.util.Base64;
import java.util.Map;

@Service
public class ImgBBService {

    // La key viene del application.properties — nunca va en el código fuente
    @Value("${imgbb.api.key}")
    private String apiKey;

    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * Sube una imagen a ImgBB y devuelve la URL pública permanente.
     *
     * @param archivo El archivo de imagen que llegó desde el frontend
     * @param nombre  Nombre descriptivo para identificar la imagen (ej: "fotos-antes")
     * @return URL pública de la imagen en ImgBB
     */
    public String subirImagen(MultipartFile archivo, String nombre) {
        try {
            // Convertir la imagen a base64
            byte[] bytes = archivo.getBytes();
            String base64 = Base64.getEncoder().encodeToString(bytes);

            // Construir el cuerpo de la petición
            MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
            body.add("image", base64);
            body.add("name", nombre + "_" + System.currentTimeMillis());

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);

            // Llamar a la API de ImgBB con la key del servidor
            String url = "https://api.imgbb.com/1/upload?key=" + apiKey;
            ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> data = (Map<String, Object>) response.getBody().get("data");
                if (data != null && data.containsKey("display_url")) {
                    return (String) data.get("display_url");
                }
            }

            throw new RuntimeException("ImgBB no devolvió una URL válida.");

        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Error al subir la imagen: " + e.getMessage());
        }
    }
}