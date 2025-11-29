package org.jala.university.domain.entity;

import org.jala.university.domain.enums.DocumentFormat;
import org.jala.university.domain.enums.DocumentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;
// Se eliminan los imports de Stream, Arguments y Consumer

import static org.junit.jupiter.api.Assertions.*;

public class AttachedDocumentTest {
    // Datos base que se usarán en varias pruebas
    private UUID solicitudId;
    private UUID clienteId;
    private DocumentType documentType;
    private DocumentFormat documentFormat;
    private String fileName;
    private String urlStorage;
    private Long documentSize;
    private LocalDateTime uploadedAt;
    private byte[] fileContent;
    private UUID id;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /**
     * Configuración base para crear datos de prueba consistentes.
     * Se ejecuta antes de cada @Test.
     */
    @BeforeEach
    void setup() {
        solicitudId = UUID.randomUUID();
        clienteId = UUID.randomUUID();
        documentType = DocumentType.IDENTIFICACION;
        documentFormat = DocumentFormat.PDF;
        fileName = "document.pdf";
        urlStorage = "/home/Descargas";
        documentSize = 1024L;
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
        document.setSolicitudId(solicitudId);
        document.setClienteId(clienteId);
        document.setDocumentType(documentType);
        document.setDocumentFormat(documentFormat);
        document.setFileName(fileName);
        document.setUrlStorage(urlStorage);
        document.setDocumentSize(documentSize);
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
        assertEquals(solicitudId, document.getSolicitudId());
        assertEquals(clienteId, document.getClienteId());
        assertEquals(documentType, document.getDocumentType());
        assertEquals(documentFormat, document.getDocumentFormat());
        assertEquals(fileName, document.getFileName());
        assertEquals(urlStorage, document.getUrlStorage());
        assertEquals(documentSize, document.getDocumentSize());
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
                solicitudId, clienteId, documentType, documentFormat,
                fileName, urlStorage, documentSize, uploadedAt, fileContent
        );

        // Assert
        assertEquals(solicitudId, document.getSolicitudId());
        assertEquals(clienteId, document.getClienteId());
        assertEquals(documentType, document.getDocumentType());
        assertEquals(documentFormat, document.getDocumentFormat());
        assertEquals(fileName, document.getFileName());
        assertEquals(urlStorage, document.getUrlStorage());
        assertEquals(documentSize, document.getDocumentSize());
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
                .solicitudId(solicitudId)
                .clienteId(clienteId)
                .documentType(documentType)
                .documentFormat(documentFormat)
                .fileName(fileName)
                .urlStorage(urlStorage)
                .documentSize(documentSize)
                .uploadedAt(uploadedAt)
                .fileContent(fileContent)
                .build();
        // Assert
        assertEquals(solicitudId, document.getSolicitudId());
        assertEquals(clienteId, document.getClienteId());
        assertEquals(documentType, document.getDocumentType());
        assertEquals(documentFormat, document.getDocumentFormat());
        assertEquals(fileName, document.getFileName());
        assertEquals(urlStorage, document.getUrlStorage());
        assertEquals(documentSize, document.getDocumentSize());
        assertEquals(uploadedAt, document.getUploadedAt());
        assertArrayEquals(fileContent, document.getFileContent());

        // Assert BaseEntity fields (should be null/default for builder)
        assertNull(document.getId());
        assertNull(document.getCreatedAt());
        assertNull(document.getUpdatedAt());
    }
    // --- Tests for toString() ---
    @Test
    void toString_shouldReturnStringContainingFieldValues() {
        AttachedDocument document = createBaseDocument();
        String resultString = document.toString();

        assertNotNull(resultString);
        assertTrue(resultString.contains(fileName));
        assertTrue(resultString.contains(clienteId.toString()));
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
     @Test
    void equalsAndHashCode_whenObjectsAreIdentical_shouldBeEqual() {
        //Arrange
        AttachedDocument document1 = createBaseDocument();
        AttachedDocument document2 = createBaseDocument();
        //Act
         // Assert
        assertTrue(document1.equals(document2));
        assertEquals(document1.hashCode(), document2.hashCode());
    }
    @Test
    void equals_whenComparingSameInstance_shouldReturnTrue() {
        //Arrange
        AttachedDocument document = createBaseDocument();
        //Act
        //Assert
        assertTrue(document.equals(document));
    }
    @Test
    void equals_whenComparingWithNull_shouldReturnFalse() {
        //Arrange
        AttachedDocument document = createBaseDocument();
        //Act
        //Assert
        assertFalse(document.equals(null));
    }
    @Test
    void equals_whenComparingWithDifferentClass_shouldReturnFalse() {
        //Arrange
        AttachedDocument document = createBaseDocument();
        //Act
        //Assert
        assertFalse(document.equals(new Object()));
    }
    @Test
    void equalsAndHashCode_whenSameFieldInBothAreNull_shouldBeEqual() {
        //Arrange
        AttachedDocument document1 = createBaseDocument();
        AttachedDocument document2 = createBaseDocument();
        //Act
        document1.setSolicitudId(null);
        document2.setSolicitudId(null);
        //Assert
        assertTrue(document1.equals(document2));
        assertEquals(document1.hashCode(), document2.hashCode());
    }
    @Test
    void equalsAndHashCode_whenIdDiffers_shouldBeUnequal() {
        //Arrange
        AttachedDocument document1 = createBaseDocument();
        AttachedDocument document2 = createBaseDocument();
        //Act
        document2.setId(UUID.randomUUID());
        //Assert
        assertFalse(document1.equals(document2));
        assertNotEquals(document1.hashCode(), document2.hashCode());
    }
    @Test
    void equalsAndHashCode_whenSolicitudIdDiffers_shouldBeUnequal() {
        //Arrange
        AttachedDocument document1 = createBaseDocument();
        AttachedDocument document2 = createBaseDocument();
        //Act
        document2.setSolicitudId(UUID.randomUUID());
        //Assert
        assertFalse(document1.equals(document2));
        assertNotEquals(document1.hashCode(), document2.hashCode());
    }
    @Test
    void equalsAndHashCode_whenClienteIdDiffers_shouldBeUnequal() {
        //Arrange
        AttachedDocument document1 = createBaseDocument();
        AttachedDocument document2 = createBaseDocument();
        //Act
        document2.setClienteId(UUID.randomUUID());
        //Assert
        assertFalse(document1.equals(document2));
        assertNotEquals(document1.hashCode(), document2.hashCode());
    }
    @Test
    void equalsAndHashCode_whenDocumentTypeDiffers_shouldBeUnequal() {
        //Arrange
        AttachedDocument document1 = createBaseDocument();
        AttachedDocument document2 = createBaseDocument();
        //Act
        document2.setDocumentType(DocumentType.COMPROBANTE_INGRESOS);
        //Assert
        assertFalse(document1.equals(document2));
        assertNotEquals(document1.hashCode(), document2.hashCode());
    }
    @Test
    void equalsAndHashCode_whenDocumentFormatDiffers_shouldBeUnequal() {
        //Arrange
        AttachedDocument document1 = createBaseDocument();
        AttachedDocument document2 = createBaseDocument();
        //Act
        document2.setDocumentFormat(DocumentFormat.JPG);
        //Assert
        assertFalse(document1.equals(document2));
        assertNotEquals(document1.hashCode(), document2.hashCode());
    }
    @Test
    void equalsAndHashCode_whenFileNameDiffers_shouldBeUnequal() {
        //Arrange
        AttachedDocument document1 = createBaseDocument();
        AttachedDocument document2 = createBaseDocument();
        //Act
        document2.setFileName("otro_documento.pdf");
        //Assert
        assertFalse(document1.equals(document2));
        assertNotEquals(document1.hashCode(), document2.hashCode());
    }
    @Test
    void equalsAndHashCode_whenUrlStorageDiffers_shouldBeUnequal() {
        //Arrange
        AttachedDocument document1 = createBaseDocument();
        AttachedDocument document2 = createBaseDocument();
        //Act
        document2.setUrlStorage("/otra/ruta");
        //Assert
        assertFalse(document1.equals(document2));
        assertNotEquals(document1.hashCode(), document2.hashCode());
    }
    @Test
    void equalsAndHashCode_whenDocumentSizeDiffers_shouldBeUnequal() {
        //Arrange
        AttachedDocument document1 = createBaseDocument();
        AttachedDocument document2 = createBaseDocument();
        //Act
        document2.setDocumentSize(9999L);
        //Assert
        assertFalse(document1.equals(document2));
        assertNotEquals(document1.hashCode(), document2.hashCode());
    }
    @Test
    void equalsAndHashCode_whenUploadedAtDiffers_shouldBeUnequal() {
        //Arrange
        AttachedDocument document1 = createBaseDocument();
        AttachedDocument document2 = createBaseDocument();
        //Act
        document2.setUploadedAt(uploadedAt.plusDays(1));
        //Assert
        assertFalse(document1.equals(document2));
        assertNotEquals(document1.hashCode(), document2.hashCode());
    }
    @Test
    void equalsAndHashCode_whenFileContentDiffers_shouldBeUnequal() {
        //Arrange
        AttachedDocument document1 = createBaseDocument();
        AttachedDocument document2 = createBaseDocument();
        //Act
        document2.setFileContent(new byte[]{9, 8, 7});
        //Assert
        assertFalse(document1.equals(document2));
        assertNotEquals(document1.hashCode(), document2.hashCode());
    }
    @Test
    void equalsAndHashCode_whenFileContentIsNullInOne_shouldBeUnequal() {
        //Arrange
        AttachedDocument document1 = createBaseDocument();
        AttachedDocument document2 = createBaseDocument();
        //Act
        document2.setFileContent(null);
        //Assert
        assertFalse(document1.equals(document2));
        assertNotEquals(document1.hashCode(), document2.hashCode());
    }
     @Test
    void equalsAndHashCode_whenFileNameIsNullInBoth_shouldBeEqual() {
        //Arrange
        AttachedDocument document1 = createBaseDocument();
        AttachedDocument document2 = createBaseDocument();
        //Act
        document1.setFileName(null);
        document2.setFileName(null);
        //Assert
        assertTrue(document1.equals(document2));
        assertEquals(document1.hashCode(), document2.hashCode());
    }
    @Test
    void equalsAndHashCode_whenFileNameIsNullInOne_shouldBeUnequal() {
        //Arrange
        AttachedDocument document1 = createBaseDocument();
        AttachedDocument document2 = createBaseDocument();
        //Act
        document2.setFileName(null);
        //Assert
        assertFalse(document1.equals(document2));
        assertNotEquals(document1.hashCode(), document2.hashCode());
    }
    @Test
    void equalsAndHashCode_whenDocumentSizeIsNullInBoth_shouldBeEqual() {
        //Arrange
        AttachedDocument document1 = createBaseDocument();
        AttachedDocument document2 = createBaseDocument();
        //Act
        document1.setDocumentSize(null);
        document2.setDocumentSize(null);
        //Assert
        assertTrue(document1.equals(document2));
        assertEquals(document1.hashCode(), document2.hashCode());
    }
    @Test
    void equalsAndHashCode_whenDocumentSizeIsNullInOne_shouldBeUnequal() {
        //Arrange
        AttachedDocument document1 = createBaseDocument();
        AttachedDocument document2 = createBaseDocument();
        //Act
        document2.setDocumentSize(null);
        //Assert
        assertFalse(document1.equals(document2));
        assertNotEquals(document1.hashCode(), document2.hashCode());
    }
    @Test
    void equalsAndHashCode_whenDocumentTypeIsNullInBoth_shouldBeEqual() {
        //Arrange
        AttachedDocument document1 = createBaseDocument();
        AttachedDocument document2 = createBaseDocument();
        //Act
        document1.setDocumentType(null);
        document2.setDocumentType(null);
        //Assert
        assertTrue(document1.equals(document2));
        assertEquals(document1.hashCode(), document2.hashCode());
    }
    @Test
    void equalsAndHashCode_whenDocumentTypeIsNullInOne_shouldBeUnequal() {
        //Arrange
        AttachedDocument document1 = createBaseDocument();
        AttachedDocument document2 = createBaseDocument();
        //Act
        document2.setDocumentType(null);
        //Assert
        assertFalse(document1.equals(document2));
        assertNotEquals(document1.hashCode(), document2.hashCode());
    }
    @Test
    void equalsAndHashCode_whenFileContentIsNullInBoth_shouldBeEqual() {
        //Arrange
        AttachedDocument document1 = createBaseDocument();
        AttachedDocument document2 = createBaseDocument();
        //Act
        document1.setFileContent(null);
        document2.setFileContent(null);
        //Assert
        assertTrue(document1.equals(document2));
        assertEquals(document1.hashCode(), document2.hashCode());
    }
    @Test
    void equalsAndHashCode_whenIdIsNullInOne_shouldBeUnequal() {
        //Arrange
        AttachedDocument document1 = createBaseDocument();
        AttachedDocument document2 = createBaseDocument();
        //Act
        document1.setId(null);
        //Assert
        assertFalse(document1.equals(document2));
        assertNotEquals(document1.hashCode(), document2.hashCode());
    }
    @Test
    void equalsAndHashCode_whenClienteIdIsNullInBoth_shouldBeEqual() {
        //Arrange
        AttachedDocument document1 = createBaseDocument();
        AttachedDocument document2 = createBaseDocument();
        //Act
        document1.setClienteId(null);
        document2.setClienteId(null);
        //Assert
        assertTrue(document1.equals(document2));
        assertEquals(document1.hashCode(), document2.hashCode());
    }
    @Test
    void equalsAndHashCode_whenClienteIdIsNullInOne_shouldBeUnequal() {
        //Arrange
        AttachedDocument document1 = createBaseDocument();
        AttachedDocument document2 = createBaseDocument();
        //Act
        document2.setClienteId(null);
        //Assert
        assertFalse(document1.equals(document2));
        assertNotEquals(document1.hashCode(), document2.hashCode());
    }
    @Test
    void equalsAndHashCode_whenUploadedAtIsNullInBoth_shouldBeEqual() {
        //Arrange
        AttachedDocument document1 = createBaseDocument();
        AttachedDocument document2 = createBaseDocument();
        //Act
        document1.setUploadedAt(null);
        document2.setUploadedAt(null);
        //Assert
        assertTrue(document1.equals(document2));
        assertEquals(document1.hashCode(), document2.hashCode());
    }
    @Test
    void equalsAndHashCode_whenUploadedAtIsNullInOne_shouldBeUnequal() {
        //Arrange
        AttachedDocument document1 = createBaseDocument();
        AttachedDocument document2 = createBaseDocument();
        //Act
        document2.setUploadedAt(null);
        //Assert
        assertFalse(document1.equals(document2));
        assertNotEquals(document1.hashCode(), document2.hashCode());
    }
    @Test
    void equalsAndHashCode_whenSolicitudIdIsNullInOne_shouldBeUnequal() {
        //Arrange
        AttachedDocument document1 = createBaseDocument();
        AttachedDocument document2 = createBaseDocument();
        //Act
        document2.setSolicitudId(null);
        //Assert
        assertFalse(document1.equals(document2));
        assertNotEquals(document1.hashCode(), document2.hashCode());
    }
    @Test
    void equalsAndHashCode_whenDocumentFormatIsNullInBoth_shouldBeEqual() {
        //Arrange
        AttachedDocument document1 = createBaseDocument();
        AttachedDocument document2 = createBaseDocument();
        //Act
        document1.setDocumentFormat(null);
        document2.setDocumentFormat(null);
        //Assert
        assertTrue(document1.equals(document2));
        assertEquals(document1.hashCode(), document2.hashCode());
    }
    @Test
    void equalsAndHashCode_whenDocumentFormatIsNullInOne_shouldBeUnequal() {
        //Arrange
        AttachedDocument document1 = createBaseDocument();
        AttachedDocument document2 = createBaseDocument();
        //Act
        document2.setDocumentFormat(null);
        //Assert
        assertFalse(document1.equals(document2));
        assertNotEquals(document1.hashCode(), document2.hashCode());
    }
    @Test
    void equalsAndHashCode_whenUrlStorageIsNullInBoth_shouldBeEqual() {
        //Arrange
        AttachedDocument document1 = createBaseDocument();
        AttachedDocument document2 = createBaseDocument();
        //Act
        document1.setUrlStorage(null);
        document2.setUrlStorage(null);
        //Assert
        assertTrue(document1.equals(document2));
        assertEquals(document1.hashCode(), document2.hashCode());
    }
    @Test
    void equalsAndHashCode_whenUrlStorageIsNullInOne_shouldBeUnequal() {
        //Arrange
        AttachedDocument document1 = createBaseDocument();
        AttachedDocument document2 = createBaseDocument();
        //Act
        document2.setUrlStorage(null);
        //Assert
        assertFalse(document1.equals(document2));
        assertNotEquals(document1.hashCode(), document2.hashCode());
    }
}
