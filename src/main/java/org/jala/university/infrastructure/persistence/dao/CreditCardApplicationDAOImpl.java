package org.jala.university.infrastructure.persistence.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.enums.EstadoSolicitud; // Importar EstadoSolicitud
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Implementación de la interfaz {@link CreditCardApplicationDAO}.
 * <p>
 * Proporciona las operaciones de persistencia para la entidad {@link CreditCardApplication}
 * utilizando JPA y un {@link EntityManager}.
 * </p>
 *
 * @author Equipo de Desarrollo - Jala University
 * @version 1.0
 * @since 2024-01
 */
@Repository
@Transactional
public class CreditCardApplicationDAOImpl implements CreditCardApplicationDAO {

    @PersistenceContext
    private EntityManager entityManager;

    /**
     * Constructor para inyección manual, utilizado por ServiceFactory o para pruebas.
     *
     * @param entityManager El gestor de entidades a ser utilizado por este DAO.
     */
    public CreditCardApplicationDAOImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    /**
     * Constructor por defecto para la inyección de dependencias de Spring.
     * Spring utilizará este constructor e inyectará el EntityManager a través de @PersistenceContext.
     */
    public CreditCardApplicationDAOImpl() {
        // Constructor por defecto
    }

    /**
     * Busca una solicitud de tarjeta de crédito por su identificador único.
     *
     * @param id El UUID de la solicitud a buscar.
     * @return Un {@link Optional} que contiene la {@link CreditCardApplication} si se encuentra,
     *         o un {@link Optional#empty()} si no existe.
     */
    @Override
    @Transactional(readOnly = true)
    public Optional<CreditCardApplication> findById(UUID id) {
        return Optional.ofNullable(entityManager.find(CreditCardApplication.class, id));
    }

    /**
     * Guarda una solicitud de tarjeta de crédito en la base de datos.
     * Si la solicitud ya existe, la actualiza; de lo contrario, la persiste como nueva.
     *
     * @param application La {@link CreditCardApplication} a guardar.
     * @return La {@link CreditCardApplication} guardada, que puede incluir un ID generado.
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
     * Actualiza una solicitud de tarjeta de crédito existente en la base de datos.
     *
     * @param application La {@link CreditCardApplication} a actualizar.
     */
    @Override
    public void update(CreditCardApplication application) {
        entityManager.merge(application);
    }

    /**
     * Busca todas las solicitudes de tarjeta de crédito en la base de datos.
     *
     * @return Una {@link List} de todas las {@link CreditCardApplication}.
     */
    @Override
    @Transactional(readOnly = true)
    public List<CreditCardApplication> findAll() {
        return entityManager.createQuery("SELECT c FROM CreditCardApplication c LEFT JOIN FETCH c.attachedDocuments",
                        CreditCardApplication.class).getResultList();
    }

    /**
     * Busca todas las solicitudes de tarjeta de crédito asociadas a un ID de usuario específico.
     *
     * @param userId El UUID del usuario cuyas solicitudes se desean recuperar.
     * @return Una {@link List} de {@link CreditCardApplication} asociadas al usuario.
     *         Retorna una lista vacía si no se encuentran solicitudes.
     */
    @Override
    @Transactional(readOnly = true)
    public List<CreditCardApplication> findByUserId(UUID userId) {
        return entityManager.createQuery(
                        "SELECT c FROM CreditCardApplication c WHERE c.userId = :userId",
                        CreditCardApplication.class)
                .setParameter("userId", userId)
                .getResultList();
    }

    /**
     * Actualiza el estado de una solicitud de tarjeta de crédito específica.
     *
     * @param applicationId El UUID de la solicitud cuyo estado se va a actualizar.
     * @param status El nuevo estado de la solicitud como String.
     */
    @Override
    public void updateApplicationStatus(UUID applicationId, String status) {
        CreditCardApplication app = entityManager.find(CreditCardApplication.class, applicationId);
        if (app != null) {
            app.setStatus(EstadoSolicitud.valueOf(status)); // Convertir String a EstadoSolicitud
            entityManager.merge(app);
        }
    }
}
