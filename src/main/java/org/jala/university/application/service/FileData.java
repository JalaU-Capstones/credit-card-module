package org.jala.university.application.service;

/**
 * DTO (Data Transfer Object) para transferir datos de archivos entre capas de la aplicación.
 * Esta clase reemplaza el uso de `MultipartFile` cuando no está disponible en el classpath,
 * encapsulando la información esencial de un archivo.
 *
 * @author Equipo de Desarrollo - Jala University
 * @version 1.0
 * @since 2024-01
 */
public class FileData {
    /**
     * El nombre original del archivo tal como fue proporcionado por el usuario.
     */
    private String originalFileName;

    /**
     * El contenido binario del archivo como un array de bytes.
     */
    private byte[] content;

    /**
     * El tamaño del archivo en bytes.
     */
    private long size;

    /**
     * El tipo de contenido (MIME type) del archivo, por ejemplo, "application/pdf" o "image/jpeg".
     */
    private String contentType;

    /**
     * Constructor por defecto de FileData.
     */
    public FileData() {
    }

    /**
     * Constructor para crear una instancia de FileData con todos sus atributos.
     *
     * @param originalFileName El nombre original del archivo.
     * @param content El contenido binario del archivo.
     * @param size El tamaño del archivo en bytes.
     * @param contentType El tipo de contenido (MIME type) del archivo.
     */
    public FileData(String originalFileName, byte[] content, long size, String contentType) {
        this.originalFileName = originalFileName;
        this.content = content;
        this.size = size;
        this.contentType = contentType;
    }

    /**
     * Obtiene el nombre original del archivo.
     *
     * @return El nombre original del archivo.
     */
    public String getOriginalFileName() {
        return originalFileName;
    }

    /**
     * Establece el nombre original del archivo.
     *
     * @param originalFileName El nombre original del archivo.
     */
    public void setOriginalFileName(String originalFileName) {
        this.originalFileName = originalFileName;
    }

    /**
     * Obtiene el contenido binario del archivo.
     *
     * @return El contenido del archivo como un array de bytes.
     */
    public byte[] getContent() {
        return content;
    }

    /**
     * Establece el contenido binario del archivo.
     *
     * @param content El contenido del archivo como un array de bytes.
     */
    public void setContent(byte[] content) {
        this.content = content;
    }

    /**
     * Obtiene el tamaño del archivo en bytes.
     *
     * @return El tamaño del archivo.
     */
    public long getSize() {
        return size;
    }

    /**
     * Establece el tamaño del archivo en bytes.
     *
     * @param size El tamaño del archivo.
     */
    public void setSize(long size) {
        this.size = size;
    }

    /**
     * Obtiene el tipo de contenido (MIME type) del archivo.
     *
     * @return El tipo de contenido del archivo.
     */
    public String getContentType() {
        return contentType;
    }

    /**
     * Establece el tipo de contenido (MIME type) del archivo.
     *
     * @param contentType El tipo de contenido del archivo.
     */
    public void setContentType(String contentType) {
        this.contentType = contentType;
    }
}
