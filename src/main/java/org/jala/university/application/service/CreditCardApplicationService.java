package org.jala.university.application.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.jala.university.application.dto.AttachedDocumentDto;
import org.jala.university.domain.entity.CreditCardApplication;

/**
 * Interfaz para el servicio de gestión de solicitudes de tarjeta de crédito.
 * Define las operaciones de negocio relacionadas con la creación, actualización,
 * y consulta de solicitudes, incluyendo la gestión de documentos adjuntos.
 *
 * @author Equipo de Desarrollo - Jala University
 * @version 1.0
 * @since 2024-01
 */
public interface CreditCardApplicationService extends ApplicationService { // Extend ApplicationService

    /**
     * Envía una solicitud de tarjeta de crédito para su procesamiento.
     *
     * @param application La solicitud de tarjeta de crédito a enviar.
     * @return La solicitud de tarjeta de crédito enviada.
     */
    CreditCardApplication submitRequest(CreditCardApplication application);

    /**
     * Guarda una solicitud de tarjeta de crédito junto con sus documentos.
     *
     * @param application la solicitud a guardar
     * @param documents lista de documentos adjuntos
     * @return la solicitud guardada con documentos
     */
    CreditCardApplication saveWithDocuments(CreditCardApplication application,
        List<AttachedDocumentDto> documents);

    /**
     * Busca una solicitud de tarjeta de crédito por su identificador único.
     *
     * @param id El ID de la solicitud a buscar.
     * @return Un Optional que contiene la solicitud encontrada, o vacío si no se encuentra.
     */
    Optional<CreditCardApplication> findById(UUID id);

    /**
     * Valida el límite de crédito solicitado contra el límite máximo permitido.
     *
     * @param requestedLimit El límite de crédito solicitado por el usuario.
     * @param maxLimit El límite de crédito máximo permitido.
     * @return true si el límite solicitado es válido, false en caso contrario.
     */
    boolean validateCreditLimit(double requestedLimit, double maxLimit);

    /**
     * Calcula el límite de crédito máximo basado en el ingreso mensual.
     *
     * @param monthlyIncome El ingreso mensual del solicitante.
     * @return El límite de crédito máximo calculado.
     */
    double calculateMaxLimit(double monthlyIncome);

    /**
     * Actualiza una solicitud de tarjeta de crédito existente.
     *
     * @param application La aplicación con los detalles actualizados.
     * @return La solicitud de tarjeta de crédito actualizada.
     */
    CreditCardApplication updateCreditCardApplication(CreditCardApplication application);

    /**
     * Actualiza una solicitud de tarjeta de crédito con un ID de usuario específico.
     *
     * @param application La solicitud de tarjeta de crédito a actualizar.
     * @param userId El ID del usuario asociado con la solicitud.
     */
    void updateApplication(CreditCardApplication application, UUID userId);

    /**
     * Updates the status of an application.
     *
     * <p>This method is designed for extension. When extending this method:
     * <ul>
     *   <li>Call {@code super.updateApplicationStatus()} to maintain the base status update logic.</li>
     *   <li>Add state transition validations before updating.</li>
     * </ul>
     *
     * @param applicationId The ID of the application.
     * @param status The new status.
     * @param actingUserId The ID of the user performing the action (e.g., Credit Officer).
     * @return The updated application.
     */
    CreditCardApplication updateApplicationStatus(UUID applicationId, String status, UUID actingUserId);
}
