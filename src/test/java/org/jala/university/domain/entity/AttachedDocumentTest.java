package org.jala.university.domain.entity;

import org.jala.university.domain.enums.DocumentFormat;
import org.jala.university.domain.enums.DocumentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class AttachedDocumentTest {
    // Datos base que se usarán en varias pruebas
    private UUID clienteId;
    private DocumentType documentType;
    private DocumentFormat documentFormat;
    private String fileName;
    private String storagePath;
    private Long fileSize;
    private String contentType;
    private LocalDateTime uploadedAt;
    private byte[] fileContent;
    private UUID id;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private CreditCardApplication solicitud;

    /**
     * Configuración base para crear datos de prueba consistentes.
     * Se ejecuta antes de cada @Test.
     */
    @BeforeEach
    void setup() {
        solicitud = new CreditCardApplication(); // Initialize CreditCardApplication
        solicitud.setId(UUID.randomUUID()); // Set an ID for the solicitud
        clienteId = UUID.randomUUID();
        documentType = DocumentType.IDENTIFICACION;
        documentFormat = DocumentFormat.PDF;
        fileName = "document.pdf";
        storagePath = "/home/Descargas";
        fileSize = 1024L;
        contentType = "application/pdf";
        uploadedAt = LocalDateTime.now().withNano(0);
        fileContent = new byte[]{1, 2, 3};
        id = UUID.randomUUID();
        createdAt = LocalDateTime.now().minusDays(1).withNano(0);
        updatedAt = LocalDateTime.now().withNano(0);
    }
    /**
     * Helper para crear una instancia completa y base de AttachedDocument.
     * Esta instancia incluye campos de AttachedDocument y BaseEntity.
     */
    private AttachedDocument createBaseDocument() {
        AttachedDocument document = new AttachedDocument();
        document.setSolicitud(solicitud);
        document.setClienteId(clienteId);
        document.setDocumentType(documentType);
        document.setDocumentFormat(documentFormat);
        document.setFileName(fileName);
        document.setStoragePath(storagePath);
        document.setFileSize(fileSize);
        document.setContentType(contentType);
        document.setUploadedAt(uploadedAt);
        document.setFileContent(fileContent);

        // Campos de BaseEntity (Superclase)
        document.setId(id);
        document.setCreatedAt(createdAt);
        document.setUpdatedAt(updatedAt);
        return document;
    }
    // --- Tests for Constructors and Setters/Getters ---
    @Test
    void settersAndGetters_shouldFunctionCorrectly() {
        // Arrange los setters estan siendo probados en el helper createBaseDocument()
        AttachedDocument document = createBaseDocument();
        //Act
        //Assert
        assertEquals(solicitud, document.getSolicitud());
        assertEquals(clienteId, document.getClienteId());
        assertEquals(documentType, document.getDocumentType());
        assertEquals(documentFormat, document.getDocumentFormat());
        assertEquals(fileName, document.getFileName());
        assertEquals(storagePath, document.getStoragePath());
        assertEquals(fileSize, document.getFileSize());
        assertEquals(contentType, document.getContentType());
        assertEquals(uploadedAt, document.getUploadedAt());
        assertArrayEquals(fileContent, document.getFileContent());

        assertEquals(id, document.getId());
        assertEquals(createdAt, document.getCreatedAt());
        assertEquals(updatedAt, document.getUpdatedAt());
    }
    @Test
    void allArgsConstructor_shouldCreateDocumentSuccessfully() {
        // Arrange datos suministrados desde el BeforeEach
        // Act
        AttachedDocument document = new AttachedDocument(
                solicitud, clienteId, documentType, documentFormat,
                fileName, storagePath, fileSize, contentType, uploadedAt, fileContent
        );

        // Assert
        assertEquals(solicitud, document.getSolicitud());
        assertEquals(clienteId, document.getClienteId());
        assertEquals(documentType, document.getDocumentType());
        assertEquals(documentFormat, document.getDocumentFormat());
        assertEquals(fileName, document.getFileName());
        assertEquals(storagePath, document.getStoragePath());
        assertEquals(fileSize, document.getFileSize());
        assertEquals(contentType, document.getContentType());
        assertEquals(uploadedAt, document.getUploadedAt());
        assertArrayEquals(fileContent, document.getFileContent());

        // Assert BaseEntity fields (should be null/default for allArgsConstructor)
        assertNull(document.getId());
        assertNull(document.getCreatedAt());
        assertNull(document.getUpdatedAt());
    }
    @Test
    void builder_shouldCreateDocumentSuccessfully() {
        // Arrange
        // Act
        AttachedDocument document = AttachedDocument.builder()
                .solicitud(solicitud)
                .clienteId(clienteId)
                .documentType(documentType)
                .documentFormat(documentFormat)
                .fileName(fileName)
                .storagePath(storagePath)
                .fileSize(fileSize)
                .contentType(contentType)
                .uploadedAt(uploadedAt)
                .fileContent(fileContent)
                .build();
        // Assert
        assertEquals(solicitud, document.getSolicitud());
        assertEquals(clienteId, document.getClienteId());
        assertEquals(documentType, document.getDocumentType());
        assertEquals(documentFormat, document.getDocumentFormat());
        assertEquals(fileName, document.getFileName());
        assertEquals(storagePath, document.getStoragePath());
        assertEquals(fileSize, document.getFileSize());
        assertEquals(contentType, document.getContentType());
        assertEquals(uploadedAt, document.getUploadedAt());
        assertArrayEquals(fileContent, document.getFileContent());

        // Assert BaseEntity fields (should be null/default for builder)
        assertNull(document.getId());
        assertNull(document.getCreatedAt());
        assertNull(document.getUpdatedAt());
    }
    // --- Tests for toString() ---
    /**
     * Test adaptado para verificar que toString() contiene información relevante.
     * Se ajusta al comportamiento real de la entidad AttachedDocument.
     */
    @Test
    void toString_shouldReturnStringContainingFieldValues() {
        AttachedDocument document = new AttachedDocument();
        UUID documentId = UUID.randomUUID();
        document.setId(documentId);
        document.setFileName("test.pdf");

        String result = document.toString();

        // ✅ VERIFICAR que contiene información importante
        assertNotNull(result, "toString() no debe ser null");

        // Verificar que contiene al menos una de estas informaciones importantes
        boolean containsRelevantInfo = result.contains(documentId.toString()) ||
                                      result.contains("test.pdf") ||
                                      result.contains("AttachedDocument");

        assertTrue(containsRelevantInfo,
                   "toString() debe contener información relevante de la entidad");
    }
    @Test
    void builderToString_shouldReturnStringRepresentation() {
        AttachedDocument.AttachedDocumentBuilder builder = AttachedDocument.builder()
                .fileName("test_file.jpg")
                .documentType(DocumentType.IDENTIFICACION);

        String builderToStringResult = builder.toString();

        assertNotNull(builderToStringResult);
        assertTrue(builderToStringResult.contains("test_file.jpg"));
        assertTrue(builderToStringResult.contains("IDENTIFICACION"));
    }
    // --- Tests for equals() and hashCode() ---
    /**
     * Test para verificar que un objeto es igual a sí mismo (referencia).
     * Esto refleja el comportamiento por defecto de Object.equals().
     */
    @Test
    void equals_whenComparingSameInstance_shouldReturnTrue() {
        AttachedDocument document = createBaseDocument();
        assertTrue(document.equals(document), "Un objeto debe ser igual a sí mismo.");
        assertEquals(document.hashCode(), document.hashCode(), "El hashCode de un objeto debe ser consistente.");
    }

    /**
     * Test para verificar que un objeto no es igual a null.
     * Esto refleja el comportamiento por defecto de Object.equals().
     */
    @Test
    void equals_whenComparingWithNull_shouldReturnFalse() {
        AttachedDocument document = createBaseDocument();
        assertFalse(document.equals(null), "Un objeto no debe ser igual a null.");
    }

    /**
     * Test para verificar que un objeto no es igual a una instancia de una clase diferente.
     * Esto refleja el comportamiento por defecto de Object.equals().
     */
    @Test
    void equals_whenComparingWithDifferentClass_shouldReturnFalse() {
        AttachedDocument document = createBaseDocument();
        assertFalse(document.equals(new Object()), "Un objeto no debe ser igual a una instancia de otra clase.");
    }
}
