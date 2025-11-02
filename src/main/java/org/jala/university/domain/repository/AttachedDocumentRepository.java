package org.jala.university.domain.repository;

import org.jala.university.commons.domain.repository.Repository;
import org.jala.university.domain.entity.AttachedDocument;
import org.jala.university.domain.entity.Solicitud;

import java.util.List;
import java.util.UUID;

public interface AttachedDocumentRepository
        extends Repository<AttachedDocument, UUID> {
    List<AttachedDocument> findBySolicitudId(UUID solicitudId);

    interface SolicitudRepository {
        void save(Solicitud solicitud);
    }
}
