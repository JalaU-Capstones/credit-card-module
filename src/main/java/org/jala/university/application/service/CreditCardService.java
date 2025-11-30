package org.jala.university.application.service;

import org.jala.university.application.dto.AttachedDocumentDto;
import org.jala.university.domain.entity.CreditCard;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.entity.Transaction; // Importar Transaction

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Interfaz de servicio para la gestión de operaciones relacionadas con tarjetas de crédito.
 * <p>
 * Define las operaciones de negocio principales para el ciclo de vida de las solicitudes
 * de tarjetas de crédito, incluyendo la presentación, guardado con documentos,
 * y la recuperación de solicitudes, así como la gestión de límites y transacciones.
 * </p>
 *
 * @author Equipo de Desarrollo - Jala University
 * @version 1.0
 * @since 2024-01
 */
public interface CreditCardService {

    /**
     * Procesa la presentación de una nueva solicitud de tarjeta de crédito.
     * Este método se encarga de la lógica inicial de una solicitud.
     *
     * @param application La entidad CreditCardApplication que representa la solicitud a presentar.
     * @return La solicitud de tarjeta de crédito procesada.
     */
    CreditCardApplication submitRequest(CreditCardApplication application);

    /**
     * Guarda una solicitud de tarjeta de crédito junto con sus documentos adjuntos.
     * Este método es útil cuando la solicitud y los documentos se manejan en conjunto.
     *
     * @param application La entidad CreditCardApplication a guardar.
     * @param documents   Una lista de DTOs de AttachedDocumentDto que representan los documentos a adjuntar.
     * @return La solicitud de tarjeta de crédito guardada con los documentos asociados.
     */
    CreditCardApplication saveWithDocuments(CreditCardApplication application, List<AttachedDocumentDto> documents);

    /**
     * Busca una solicitud de tarjeta de crédito por su identificador único.
     *
     * @param id El UUID de la solicitud a buscar.
     * @return Un Optional que contiene la CreditCardApplication si se encuentra, o un Optional vacío si no.
     */
    Optional<CreditCardApplication> findById(UUID id);

    /**
     * Valida el límite de crédito solicitado por el usuario contra el límite máximo permitido.
     *
     * @param requestedLimit El límite de crédito que el usuario desea.
     * @param maxLimit El límite de crédito máximo calculado para el usuario.
     * @return {@code true} si el límite solicitado es válido, {@code false} en caso contrario.
     */
    boolean validateCreditLimit(double requestedLimit, double maxLimit);

    /**
     * Calcula el límite de crédito máximo que un usuario puede obtener basado en su ingreso mensual.
     *
     * @param monthlyIncome El ingreso mensual del usuario.
     * @return El límite de crédito máximo calculado.
     */
    double calculateMaxLimit(double monthlyIncome);

    /**
     * Actualiza una solicitud de tarjeta de crédito existente.
     *
     * @param application La solicitud de tarjeta de crédito con los datos actualizados.
     * @return La solicitud de tarjeta de crédito actualizada.
     */
    CreditCardApplication updateCreditCardApplication(CreditCardApplication application);

    /**
     * Procesa una compra realizada con una tarjeta de crédito.
     *
     * @param transaction La transacción a procesar.
     * @return La transacción procesada.
     */
    Transaction processPurchase(Transaction transaction);

    /**
     * Obtiene una lista de tarjetas de crédito activas para un usuario específico.
     *
     * @param userId El ID del usuario.
     * @return Una lista de objetos {@link CreditCard} activas.
     */
    List<CreditCard> getActiveCardsByUser(UUID userId);
}
