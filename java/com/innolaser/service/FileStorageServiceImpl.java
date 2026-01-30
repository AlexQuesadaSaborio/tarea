package com.innolaser.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileStorageServiceImpl implements FileStorageService {

    private static final String UPLOAD_DIR_CATALOGO = "uploads/catalogo";
    private static final String UPLOAD_DIR_TICKETS = "uploads/tickets";

    @Override
    public String guardarImagenCatalogo(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            return null;
        }

        String original = file.getOriginalFilename() == null ? "img" : file.getOriginalFilename();
        String ext = original.contains(".") ? original.substring(original.lastIndexOf(".")) : ".jpg";

        String nombreFinal = UUID.randomUUID() + ext;

        try {
            Path ruta = Paths.get(UPLOAD_DIR_CATALOGO).toAbsolutePath();
            Files.createDirectories(ruta);

            Path destino = ruta.resolve(nombreFinal);
            file.transferTo(destino.toFile());

            return "/uploads/catalogo/" + nombreFinal;

        } catch (IOException ex) {
            throw new RuntimeException("No se pudo guardar la imagen del catálogo.", ex);
        }
    }

    @Override
    public String guardarAdjuntoTicket(MultipartFile archivoAdjunto) {

        if (archivoAdjunto == null || archivoAdjunto.isEmpty()) {
            return null;
        }

        String contentType = archivoAdjunto.getContentType();
        if (contentType == null
                || !(contentType.startsWith("image/") || contentType.equalsIgnoreCase("application/pdf"))) {
            throw new IllegalArgumentException("Solo se permiten imágenes o archivos PDF.");
        }

        String original = archivoAdjunto.getOriginalFilename() == null ? "archivo" : archivoAdjunto.getOriginalFilename();
        String ext = original.contains(".") ? original.substring(original.lastIndexOf(".")) : "";

        String nombreFinal = UUID.randomUUID() + ext;

        try {
            Path ruta = Paths.get(UPLOAD_DIR_TICKETS).toAbsolutePath();
            Files.createDirectories(ruta);

            Path destino = ruta.resolve(nombreFinal);
            archivoAdjunto.transferTo(destino.toFile());

            return "/uploads/tickets/" + nombreFinal;

        } catch (IOException ex) {
            throw new RuntimeException("No se pudo guardar el archivo adjunto del ticket.", ex);
        }
    }
}