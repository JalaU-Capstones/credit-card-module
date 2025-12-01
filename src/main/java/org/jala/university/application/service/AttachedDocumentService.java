package org.jala.university.application.service;

import org.jala.university.domain.entity.AttachedDocument;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

/**
 * Interfaz para el servicio de gestión de documentos adjuntos.
 * Define las operaciones disponibles para manejar documentos adjuntos
 * a solicitudes de tarjeta de crédito.
 *
 * @author Equipo de Desarrollo - Jala University
 * @version 1.0
 * @since 2024-01
 */
public interface AttachedDocumentService {

    /**
     * Guarda un documento adjunto y lo vincula a una solicitud de tarjeta de crédito.
     * Este método maneja el almacenamiento físico del archivo y la persistencia de sus metadatos.
     *
     * @param fileData Los datos del archivo a guardar, encapsulados en un objeto FileData.
     * @param applicationId El ID de la solicitud de tarjeta de crédito a la que se adjuntará el documento.
     * @param documentType El tipo de documento (e.g., IDENTIFICACION, COMPROBANTE_INGRESOS).
     * @param clienteId El ID del cliente propietario del documento.
     * @return La entidad AttachedDocument guardada.
     * @throws IOException Si ocurre un error durante el almacenamiento físico del archivo.
     * @throws java.util.NoSuchElementException Si la solicitud de tarjeta de crédito no se encuentra.
     */
    AttachedDocument saveDocumentForApplication(
            FileData fileData,
            UUID applicationId,
            org.jala.university.domain.enums.DocumentType documentType,
            UUID clienteId) throws IOException;

    /**
     * Guarda múltiples documentos para una solicitud específica.
     *
     * @param filesData Lista de objetos FileData, cada uno representando un documento a guardar.
     * @param applicationId El ID de la solicitud de tarjeta de crédito a la que se adjuntarán los documentos.
     * @param documentTypes Lista de tipos de documentos correspondientes a cada FileData.
     * @param clienteId El ID del cliente propietario de los documentos.
     * @return Una lista de entidades AttachedDocument guardadas.
     * @throws IOException Si ocurre un error durante el almacenamiento físico de algún documento.
     * @throws java.util.NoSuchElementException Si la solicitud de tarjeta de crédito no se encuentra.
     */
    List<AttachedDocument> saveAllDocumentsForApplication(
            List<FileData> filesData,
            UUID applicationId,
            List<org.jala.university.domain.enums.DocumentType> documentTypes,
            UUID clienteId) throws IOException;
}
