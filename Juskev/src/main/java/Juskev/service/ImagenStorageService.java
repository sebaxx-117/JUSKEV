package Juskev.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

/**
 * Guarda las fotos de los productos en una carpeta del computador
 * (la ruta se define en app.upload.dir del application.properties).
 *
 * Reemplaza al servicio anterior que subía las imágenes a Supabase Storage.
 * WebConfig ya sirve esa carpeta en la URL /uploads/productos/...
 */
@Service
public class ImagenStorageService {

    @Value("${app.upload.dir}")
    private String uploadDir;

    /** Guarda el archivo y devuelve la URL con la que el navegador puede mostrarlo. */
    public String subirImagen(MultipartFile file) throws IOException {
        String original = file.getOriginalFilename() != null ? file.getOriginalFilename() : "imagen";
        // Se quitan caracteres raros del nombre para evitar problemas en la URL o en el disco
        String limpio = original.replaceAll("[^a-zA-Z0-9._-]", "_");
        String nombreArchivo = UUID.randomUUID() + "_" + limpio;

        Path carpeta = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(carpeta);

        try (InputStream in = file.getInputStream()) {
            Files.copy(in, carpeta.resolve(nombreArchivo), StandardCopyOption.REPLACE_EXISTING);
        }

        return "/uploads/productos/" + nombreArchivo;
    }
}
