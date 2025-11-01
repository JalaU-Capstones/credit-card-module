package org.jala.university;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.jala.university.application.mapper.AttachedDocumentMapper;
import org.jala.university.application.service.AttachedDocumentService;
import org.jala.university.application.service.AttachedDocumentServiceImpl;
import org.jala.university.infrastructure.persistance.AttachedDocumentRepositoryImpl;
import org.jala.university.infrastructure.persistance.storage.LocalDocumentStorage;

public final class ServiceFactory {
    private static final String PERSISTENCE_UNIT_NAME = "default";

    private static AttachedDocumentService attachedDocumentService;

    private ServiceFactory() {

    }

    public static AttachedDocumentService getAttachedDocumentService() {
        if (attachedDocumentService == null) {
            EntityManagerFactory emf = Persistence.createEntityManagerFactory(PERSISTENCE_UNIT_NAME);
            EntityManager em = emf.createEntityManager();
            AttachedDocumentRepositoryImpl repository = new AttachedDocumentRepositoryImpl(em);
            AttachedDocumentMapper mapper = new AttachedDocumentMapper();
            LocalDocumentStorage storage = new LocalDocumentStorage();

            attachedDocumentService = new AttachedDocumentServiceImpl(repository, mapper, storage);
        }
        return attachedDocumentService;
    }
}
