package org.jala.university.config;

import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.enums.EstadoSolicitud;
import org.jala.university.infrastructure.persistence.dao.CreditCardApplicationDAO;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * In-memory implementation of CreditCardApplicationDAO for testing purposes.
 * This implementation uses a ConcurrentHashMap to store applications in memory.
 *
 * <p>Note: This implementation is not thread-safe for all operations and should
 * only be used in testing environments where data persistence is not required.
 *
 * @Profile("test") Ensures this bean is only active when "test" profile is active
 */
@Repository
@Profile("test")
public class InMemoryCreditCardApplicationDAO implements CreditCardApplicationDAO {

    private final Map<UUID, CreditCardApplication> applications = new ConcurrentHashMap<>();

    /**
     * Guarda una solicitud de tarjeta de crédito en memoria.
     *
     * <p>Esta clase está diseñada para permitir la extensión. Al extender este método:
     * <ul>
     *   <li>Llama a {@code super.save()} para mantener la lógica base de persistencia</li>
     *   <li>Añade validaciones personalizadas antes de guardar</li>
     *   <li>Implementa lógica de auditoría o logging después de guardar</li>
     *   <li>Considera implicaciones de concurrencia para el mapa en memoria</li>
     * </ul>
     *
     * <p>Ejemplo de extensión segura:
     * <pre>{@code
     * @Override
     * public CreditCardApplication save(CreditCardApplication application) {
     *     // Validación personalizada antes de guardar
     *     validateBusinessRules(application);
     *
     *     // Llamar a implementación base
     *     CreditCardApplication saved = super.save(application);
     *
     *     // Auditoría después de guardar
     *     auditService.logSave(saved);
     *
     *     return saved;
     * }
     * }</pre>
     *
     * @param application La solicitud a guardar, no debe ser nula
     * @return La solicitud guardada con ID generado si no tenía
     * @throws IllegalArgumentException si application es nulo
     */
    @Override
    public CreditCardApplication save(CreditCardApplication application) {
        if (application == null) {
            throw new IllegalArgumentException("Application cannot be null");
        }

        if (application.getId() == null) {
            application.setId(UUID.randomUUID());
        }

        if (application.getCreatedAt() == null) {
            application.setCreatedAt(LocalDateTime.now());
        }

        application.setUpdatedAt(LocalDateTime.now());
        applications.put(application.getId(), application);
        return application;
    }

    /**
     * Busca una solicitud por su identificador único en memoria.
     *
     * <p>Esta clase está diseñada para permitir la extensión. Al extender este método:
     * <ul>
     *   <li>Llama a {@code super.findById()} para mantener la lógica base de búsqueda</li>
     *   <li>Añade lógica de caché para mejorar el rendimiento</li>
     *   <li>Implementa validaciones de seguridad o permisos</li>
     *   <li>Considera implicaciones de concurrencia para el mapa en memoria</li>
     * </ul>
     *
     * <p>Ejemplo de extensión segura:
     * <pre>{@code
     * @Override
     * public Optional<CreditCardApplication> findById(UUID id) {
     *     // Lógica de pre-búsqueda
     *     logSearchAttempt(id);
     *
     *     // Llamar a implementación base
     *     Optional<CreditCardApplication> result = super.findById(id);
     *
     *     // Lógica de post-búsqueda
     *     auditService.logSearchResult(id, result.isPresent());
     *
     *     return result;
     * }
     * }</pre>
     *
     * @param id El UUID de la solicitud, no debe ser nulo
     * @return Un Optional que contiene la solicitud si se encuentra, o vacío si no
     * @throws IllegalArgumentException si id es nulo
     */
    @Override
    public Optional<CreditCardApplication> findById(UUID id) {
        if (id == null) {
            throw new IllegalArgumentException("ID cannot be null");
        }
        return Optional.ofNullable(applications.get(id));
    }

    /**
     * Busca todas las solicitudes asociadas a un ID de usuario específico en memoria.
     *
     * <p>Esta clase está diseñada para permitir la extensión. Al extender este método:
     * <ul>
     *   <li>Llama a {@code super.findByUserId()} para mantener la lógica base de filtrado</li>
     *   <li>Añade criterios de filtrado adicionales (ej. por estado, fecha)</li>
     *   <li>Implementa lógica de paginación o ordenamiento</li>
     *   <li>Considera implicaciones de concurrencia para el mapa en memoria</li>
     * </ul>
     *
     * <p>Ejemplo de extensión segura:
     * <pre>{@code
     * @Override
     * public List<CreditCardApplication> findByUserId(UUID userId) {
     *     // Lógica de pre-filtrado
     *     validateUserAccess(userId);
     *
     *     // Llamar a implementación base
     *     List<CreditCardApplication> result = super.findByUserId(userId);
     *
     *     // Lógica de post-filtrado
     *     return filterByPermissions(result);
     * }
     * }</pre>
     *
     * @param userId El ID del usuario, no debe ser nulo
     * @return Una lista de solicitudes para el usuario, ordenada por fecha de creación descendente
     * @throws IllegalArgumentException si userId es nulo
     */
    @Override
    public List<CreditCardApplication> findByUserId(UUID userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }

        return applications.values().stream()
            .filter(app -> userId.equals(app.getUserId()))
            .sorted(Comparator.comparing(CreditCardApplication::getCreatedAt).reversed())
            .toList();
    }

    /**
     * Busca solicitudes pendientes asociadas a un ID de usuario específico en memoria.
     *
     * <p>Esta clase está diseñada para permitir la extensión. Al extender este método:
     * <ul>
     *   <li>Llama a {@code super.findPendingByUserId()} para mantener la lógica base de filtrado</li>
     *   <li>Añade criterios de filtrado adicionales (ej. por prioridad)</li>
     *   <li>Implementa lógica de paginación o notificación</li>
     *   <li>Considera implicaciones de concurrencia para el mapa en memoria</li>
     * </ul>
     *
     * <p>Ejemplo de extensión segura:
     * <pre>{@code
     * @Override
     * public List<CreditCardApplication> findPendingByUserId(UUID userId) {
     *     // Lógica de pre-filtrado
     *     logPendingSearch(userId);
     *
     *     // Llamar a implementación base
     *     List<CreditCardApplication> result = super.findPendingByUserId(userId);
     *
     *     // Lógica de post-filtrado
     *     return notifyHighPriority(result);
     * }
     * }</pre>
     *
     * @param userId El ID del usuario, no debe ser nulo
     * @return Una lista de solicitudes pendientes para el usuario, ordenada por fecha de creación descendente
     * @throws IllegalArgumentException si userId es nulo
     */
    @Override
    public List<CreditCardApplication> findPendingByUserId(UUID userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }

        return applications.values().stream()
            .filter(app -> userId.equals(app.getUserId()))
            .filter(app -> app.getStatus() == EstadoSolicitud.PENDIENTE)
            .sorted(Comparator.comparing(CreditCardApplication::getCreatedAt).reversed())
            .toList();
    }

    /**
     * Busca todas las solicitudes de tarjeta de crédito almacenadas en memoria.
     *
     * <p>Esta clase está diseñada para permitir la extensión. Al extender este método:
     * <ul>
     *   <li>Llama a {@code super.findAll()} para mantener la lógica base de recuperación</li>
     *   <li>Añade criterios de filtrado o paginación global</li>
     *   <li>Implementa lógica de seguridad para restringir el acceso a todas las solicitudes</li>
     *   <li>Considera implicaciones de rendimiento para grandes volúmenes de datos</li>
     * </ul>
     *
     * <p>Ejemplo de extensión segura:
     * <pre>{@code
     * @Override
     * public List<CreditCardApplication> findAll() {
     *     // Lógica de pre-recuperación
     *     checkAdminPermissions();
     *
     *     // Llamar a implementación base
     *     List<CreditCardApplication> result = super.findAll();
     *
     *     // Lógica de post-recuperación
     *     return anonymizeSensitiveData(result);
     * }
     * }</pre>
     *
     * @return Una lista de todas las solicitudes, ordenada por fecha de creación descendente
     */
    @Override
    public List<CreditCardApplication> findAll() {
        return applications.values().stream()
            .sorted(Comparator.comparing(CreditCardApplication::getCreatedAt).reversed())
            .toList();
    }

    /**
     * Finds applications by a list of statuses.
     *
     * @param statuses A list of {@link EstadoSolicitud} to filter by.
     * @return List of applications matching any of the provided statuses.
     */
    @Override
    public List<CreditCardApplication> findByStatuses(List<EstadoSolicitud> statuses) {
        if (statuses == null || statuses.isEmpty()) {
            return findAll(); // If no statuses provided, return all applications
        }
        return applications.values().stream()
            .filter(app -> statuses.contains(app.getStatus()))
            .sorted(Comparator.comparing(CreditCardApplication::getCreatedAt).reversed())
            .collect(Collectors.toList());
    }

    /**
     * Actualiza una solicitud de tarjeta de crédito existente en memoria.
     *
     * <p>Esta clase está diseñada para permitir la extensión. Al extender este método:
     * <ul>
     *   <li>Llama a {@code super.update()} para mantener la lógica base de actualización</li>
     *   <li>Añade validaciones de negocio antes de la actualización</li>
     *   <li>Implementa lógica de auditoría o notificación después de la actualización</li>
     *   <li>Considera implicaciones de concurrencia para el mapa en memoria</li>
     * </ul>
     *
     * <p>Ejemplo de extensión segura:
     * <pre>{@code
     * @Override
     * public CreditCardApplication update(CreditCardApplication application) {
     *     // Validación de reglas de negocio
     *     validateUpdateRules(application);
     *
     *     // Llamar a implementación base
     *     CreditCardApplication updated = super.update(application);
     *
     *     // Notificación de actualización
     *     notificationService.notifyUpdate(updated);
     *
     *     return updated;
     * }
     * }</pre>
     *
     * @param application La solicitud a actualizar, no debe ser nula y debe tener un ID existente
     * @return La solicitud actualizada
     * @throws IllegalArgumentException si application es nulo o no tiene ID
     * @throws NoSuchElementException si la solicitud no se encuentra en memoria
     */
    @Override
    public CreditCardApplication update(CreditCardApplication application) {
        if (application == null) {
            throw new IllegalArgumentException("Application cannot be null");
        }

        if (application.getId() == null) {
            throw new IllegalArgumentException("Application ID cannot be null for update");
        }

        if (!applications.containsKey(application.getId())) {
            throw new NoSuchElementException("Application not found with id: " + application.getId());
        }

        application.setUpdatedAt(LocalDateTime.now());
        applications.put(application.getId(), application);
        return application;
    }

    /**
     * Elimina una solicitud de tarjeta de crédito por su ID de la memoria.
     *
     * <p>Esta clase está diseñada para permitir la extensión. Al extender este método:
     * <ul>
     *   <li>Llama a {@code super.deleteById()} para mantener la lógica base de eliminación</li>
     *   <li>Añade lógica de auditoría o registro antes de la eliminación</li>
     *   <li>Implementa lógica de eliminación en cascada para entidades relacionadas</li>
     *   <li>Considera implicaciones de seguridad y permisos</li>
     * </ul>
     *
     * <p>Ejemplo de extensión segura:
     * <pre>{@code
     * @Override
     * public boolean deleteById(UUID id) {
     *     // Lógica de pre-eliminación
     *     checkDeletionPermissions(id);
     *
     *     // Llamar a implementación base
     *     boolean deleted = super.deleteById(id);
     *
     *     // Lógica de post-eliminación
     *     auditService.logDeletion(id, deleted);
     *
     *     return deleted;
     * }
     * }</pre>
     *
     * @param id El ID de la solicitud a eliminar, no debe ser nulo
     * @return true si la solicitud fue eliminada, false si no se encontró
     * @throws IllegalArgumentException si id es nulo
     */
    @Override
    public boolean deleteById(UUID id) {
        if (id == null) {
            throw new IllegalArgumentException("ID cannot be null");
        }
        return applications.remove(id) != null;
    }

    /**
     * Actualiza el estado de una solicitud de tarjeta de crédito existente en memoria.
     *
     * <p>Esta clase está diseñada para permitir la extensión. Al extender este método:
     * <ul>
     *   <li>Llama a {@code super.updateApplicationStatus()}
     *   para mantener la lógica base de actualización de estado</li>
     *   <li>Añade validaciones de transición de estado antes de la actualización</li>
     *   <li>Implementa lógica de notificación o auditoría después de la actualización de estado</li>
     *   <li>Considera implicaciones de concurrencia para el mapa en memoria</li>
     * </ul>
     *
     * <p>Ejemplo de extensión segura:
     * <pre>{@code
     * @Override
     * public CreditCardApplication updateApplicationStatus(UUID applicationId, EstadoSolicitud status) {
     *     // Validación de transición de estado
     *     validateStatusTransition(applicationId, status);
     *
     *     // Llamar a implementación base
     *     CreditCardApplication updated = super.updateApplicationStatus(applicationId, status);
     *
     *     // Notificación de cambio de estado
     *     notificationService.notifyStatusChange(updated);
     *
     *     return updated;
     * }
     * }</pre>
     *
     * @param applicationId El ID de la solicitud a actualizar, no debe ser nulo
     * @param status El nuevo estado de la solicitud, no debe ser nulo
     * @return La solicitud actualizada con el nuevo estado
     * @throws IllegalArgumentException si applicationId o status son nulos
     * @throws NoSuchElementException si la solicitud no se encuentra en memoria
     */
    @Override
    public CreditCardApplication updateApplicationStatus(UUID applicationId, EstadoSolicitud status) {
        if (applicationId == null) {
            throw new IllegalArgumentException("Application ID cannot be null");
        }

        if (status == null) {
            throw new IllegalArgumentException("Status cannot be null");
        }

        CreditCardApplication application = applications.get(applicationId);
        if (application == null) {
            throw new NoSuchElementException("Application not found with id: " + applicationId);
        }

        application.setStatus(status);
        application.setUpdatedAt(LocalDateTime.now());
        return application;
    }
}
