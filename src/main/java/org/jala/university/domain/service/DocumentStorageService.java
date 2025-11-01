package org.jala.university.domain.service;


import org.jala.university.domain.entity.DocumentFormat;
import org.jala.university.domain.entity.DocumentType;

import java.nio.file.Path;
import java.util.UUID;

public interface DocumentStorageService {
    Path store(UUID clienteId,
               DocumentType documentType,
               DocumentFormat documentFormat,
               String originalFileName,
               byte[] fileBytes);

    byte[] read(Path filePath);

    void  delete(Path filePath);
}
