package com.innolaser.service;

import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {

    String guardarImagenCatalogo(MultipartFile file);

    String guardarAdjuntoTicket(MultipartFile archivoAdjunto);
}