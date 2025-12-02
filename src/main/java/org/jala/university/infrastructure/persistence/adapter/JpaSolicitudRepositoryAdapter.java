package org.jala.university.infrastructure.persistence.adapter;

import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.repository.SolicitudRepository;
import org.springframework.context.annotation.Primary; // AGREGADO
import org.springframework.stereotype.Repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Implementación de adaptador JPA para el repositorio de solicitudes.
 * Proporciona persistencia utilizando JPA y EntityManager.
 *
 * @author Alejandro Botina Herrera
 * @version 1.0
 * @since 30 nov 2025
 * "@Primary" Indica que esta implementación tiene prioridad cuando existen
 * múltiples beans del mismo tipo.
 */
@Primary
@Repository
public class JpaSolicitudRepositoryAdapter implements SolicitudRepository {

    @PersistenceContext
    private final EntityManager entityManager;

    /**
     * Constructor para inyección de dependencias.
     *
     * @param entityManager el entity manager de JPA
     */
    public JpaSolicitudRepositoryAdapter(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    /**
     * Busca una solicitud de tarjeta de crédito por su ID.
     *
     * @param id el ID único de la solicitud
     * @return un Optional que contiene la solicitud si se encuentra, o vacío si no
     */
    @Override
    public Optional<CreditCardApplication> findById(UUID id) {
        return Optional.ofNullable(entityManager.find(CreditCardApplication.class, id));
    }

    /**
     * Recupera todas las solicitudes de tarjeta de crédito.
     *
     * @return una lista de todas las solicitudes de tarjeta de crédito
     */
    @Override
    public List<CreditCardApplication> findAll() {
        return entityManager.createQuery("SELECT a FROM CreditCardApplication a",
                CreditCardApplication.class).getResultList();
    }

    /**
     * Busca solicitudes de tarjeta de crédito por el ID de usuario.
     *
     * @param userId el ID del usuario
     * @return una lista de solicitudes de tarjeta de crédito asociadas al usuario
     */
    @Override
    public List<CreditCardApplication> findByUserId(UUID userId) {
        return entityManager.createQuery("SELECT a FROM CreditCardApplication a WHERE a.userId = :userId",
                        CreditCardApplication.class)
                .setParameter("userId", userId)
                .getResultList();
    }

    /**
     * Guarda una nueva solicitud de tarjeta de crédito o actualiza una existente.
     *
     * @param application la solicitud de tarjeta de crédito a guardar
     * @return la solicitud de tarjeta de crédito guardada
     */
    @Override
    public CreditCardApplication save(CreditCardApplication application) {
        if (application.getId() == null) {
            entityManager.persist(application);
            return application;
        } else {
            return entityManager.merge(application);
        }
    }

    /**
     * Elimina una solicitud de tarjeta de crédito por su ID.
     *
     * @param id el ID único de la solicitud a eliminar
     */
    @Override
    public void deleteById(UUID id) {
        findById(id).ifPresent(entityManager::remove);
    }
}
