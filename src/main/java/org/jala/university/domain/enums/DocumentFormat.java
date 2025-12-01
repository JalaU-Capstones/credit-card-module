package org.jala.university.domain.enums;

/**
 * Enumera los formatos de documento soportados por el sistema.
 * Define los tipos de archivo que pueden ser procesados y almacenados.
 */
public enum DocumentFormat {
    PDF,
    JPEG,
    PNG,
    GIF,
    DOC,
    DOCX,
    XLS,
    XLSX,
    TXT,
    OTHER;

    /**
     * Obtiene el formato de documento basado en la extensión del archivo.
     *
     * @param fileName nombre del archivo con extensión
     * @return el formato de documento correspondiente
     */
    public static DocumentFormat fromFileName(String fileName) {
        if (fileName == null) {
            return OTHER;
        }

        String extension = fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
        switch (extension) {
            case "pdf": return PDF;
            case "jpg": case "jpeg": return JPEG;
            case "png": return PNG;
            case "gif": return GIF;
            case "doc": return DOC;
            case "docx": return DOCX;
            case "xls": return XLS;
            case "xlsx": return XLSX;
            case "txt": return TXT;
            default: return OTHER;
        }
    }
}
