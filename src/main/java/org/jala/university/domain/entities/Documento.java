package org.jala.university.domain.entities;

import org.jala.university.domain.enums.TipoDocumento;
import org.jala.university.domain.valueobjects.DocumentoId;

import java.util.Objects;

/**
 * HU7 - CA3: Entidad Documento adjunto.
 */
public final class Documento {

    private final DocumentoId id;
    private final TipoDocumento tipo;
    private final String nombreArchivo;
    private final String rutaArchivo;
    private final long tamanioBytes;

    public Documento(DocumentoId id, TipoDocumento tipo, String nombreArchivo, String rutaArchivo) {
        this.id = Objects.requireNonNull(id, "ID requerido");
        this.tipo = Objects.requireNonNull(tipo, "Tipo requerido");
        this.nombreArchivo = Objects.requireNonNull(nombreArchivo, "Nombre de archivo requerido");
        this.rutaArchivo = Objects.requireNonNull(rutaArchivo, "Ruta requerida");
        this.tamanioBytes = 0;
    }

    // Getters
    public DocumentoId getId() {
        return id;
    }
    public TipoDocumento getTipo() {
        return tipo;
    }
    public String getNombreArchivo() {
        return nombreArchivo;
    }
    public String getRutaArchivo() {
        return rutaArchivo;
    }
    public long getTamanioBytes() {
        return tamanioBytes;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Documento documento = (Documento) o;
        return Objects.equals(id, documento.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
