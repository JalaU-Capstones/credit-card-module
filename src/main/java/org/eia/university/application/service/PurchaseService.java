package org.eia.university.application.service;

import org.eia.university.application.dto.PurchaseRequest;
import org.eia.university.application.dto.PurchaseResponse;
import org.eia.university.domain.model.DebitCard;
import org.eia.university.domain.model.Transaction;
import org.eia.university.domain.repository.IDebitCardRepository;
import org.eia.university.domain.repository.ITransactionRepository;
import org.eia.university.domain.service.IPurchaseService;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Implementación del servicio de compras con tarjeta de débito.
 * Contiene toda la lógica de negocio para procesar compras.
 *
 * Cumple con los siguientes Criterios de Aceptación:
 * - CA3: Validación de saldo disponible
 * - CA5: Registro de la transacción
 * - CA6: Notificación de resultado
 * - CA7: Manejo de transacciones (atomicidad)
 * - CA8: Validaciones adicionales
 */
public class PurchaseService implements IPurchaseService {

    private static final Logger LOGGER = Logger.getLogger(PurchaseService.class.getName());
    private static final String TRANSACTION_TYPE_PURCHASE = "COMPRA";
    private static final String TRANSACTION_STATUS_APPROVED = "APROBADA";

    private final IDebitCardRepository debitCardRepository;
    private final ITransactionRepository transactionRepository;
    private final Connection connection;

    /**
     * Constructor con inyección de dependencias
     *
     * @param debitCardRepository Repositorio de tarjetas de débito
     * @param transactionRepository Repositorio de transacciones
     * @param connection Conexión a base de datos para manejo de transacciones
     */
    public PurchaseService(IDebitCardRepository debitCardRepository,
                           ITransactionRepository transactionRepository,
                           Connection connection) {
        this.debitCardRepository = debitCardRepository;
        this.transactionRepository = transactionRepository;
        this.connection = connection;
    }

    /**
     * Procesa una compra con tarjeta de débito de forma atómica.
     *
     * Implementa CA7: Todas las operaciones se ejecutan en una transacción única.
     * Si alguna falla, se ejecuta rollback completo.
     *
     * @param request Solicitud de compra con todos los datos necesarios
     * @return Respuesta con resultado de la operación
     * @throws Exception Si ocurre un error durante el procesamiento
     */
    @Override
    public PurchaseResponse processPurchase(PurchaseRequest request) throws Exception {
        LOGGER.log(Level.INFO, "Iniciando procesamiento de compra: {0}", request);

        boolean originalAutoCommit = connection.getAutoCommit();

        try {
            // CA7: Iniciar transacción atómica
            connection.setAutoCommit(false);

            // CA8: Validar campos obligatorios
            validateRequest(request);

            // Obtener tarjeta de débito
            DebitCard card = debitCardRepository.findById(request.getCardId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Tarjeta no encontrada"));

            // CA8: Validar que la tarjeta esté activa
            if (!card.isActive()) {
                throw new IllegalStateException(
                        "La tarjeta no está activa. No se puede realizar la compra.");
            }

            // CA8: Validar que la tarjeta no esté vencida
            if (card.isExpired()) {
                throw new IllegalStateException(
                        "La tarjeta está vencida. No se puede realizar la compra.");
            }

            // CA3: Validar saldo disponible
            if (!card.hasSufficientBalance(request.getAmount())) {
                String errorMessage = String.format(
                        "Saldo insuficiente. Disponible: %s, Monto solicitado: %s",
                        formatCurrency(card.getAvailableBalance()),
                        formatCurrency(request.getAmount())
                );
                throw new IllegalStateException(errorMessage);
            }

            // CA3: Calcular nuevo saldo
            BigDecimal newBalance = card.calculateNewBalance(request.getAmount());

            // CA5: Crear y registrar transacción
            Transaction transaction = createTransaction(request, card);
            Long transactionId = transactionRepository.save(transaction);

            if (transactionId == null) {
                throw new SQLException("Error al registrar la transacción");
            }

            LOGGER.log(Level.INFO, "Transacción registrada con ID: {0}", transactionId);

            // CA5: Actualizar saldo de la tarjeta
            boolean balanceUpdated = debitCardRepository.updateBalance(
                    card.getId(),
                    newBalance
            );

            if (!balanceUpdated) {
                throw new SQLException("Error al actualizar el saldo de la tarjeta");
            }

            LOGGER.log(Level.INFO, "Saldo actualizado. Nuevo saldo: {0}", newBalance);

            // CA7: Commit de la transacción atómica
            connection.commit();

            // CA6: Crear respuesta exitosa
            PurchaseResponse response = new PurchaseResponse(
                    transactionId,
                    newBalance,
                    formatCurrency(newBalance)
            );

            LOGGER.log(Level.INFO, "Compra procesada exitosamente: {0}", response);
            return response;

        } catch (IllegalArgumentException | IllegalStateException e) {
            // CA7: Rollback en caso de error de validación
            connection.rollback();
            LOGGER.log(Level.WARNING, "Error de validación en compra: {0}", e.getMessage());

            // CA6: Retornar respuesta de error con mensaje específico
            return new PurchaseResponse(e.getMessage());

        } catch (SQLException e) {
            // CA7: Rollback en caso de error de BD
            connection.rollback();
            LOGGER.log(Level.SEVERE, "Error de base de datos al procesar compra", e);

            // CA6: Mensaje de error genérico para errores de BD
            return new PurchaseResponse(
                    "Error al procesar la compra. Por favor, intente nuevamente"
            );

        } catch (Exception e) {
            // CA7: Rollback en caso de cualquier otro error
            connection.rollback();
            LOGGER.log(Level.SEVERE, "Error inesperado al procesar compra", e);

            // CA6: Mensaje de error genérico
            return new PurchaseResponse(
                    "Error al procesar la compra. Por favor, intente nuevamente"
            );

        } finally {
            // Restaurar auto-commit original
            connection.setAutoCommit(originalAutoCommit);
        }
    }

    /**
     * Valida que la solicitud tenga todos los campos obligatorios.
     * Implementa CA2 y CA8.
     *
     * @param request Solicitud a validar
     * @throws IllegalArgumentException Si falta algún campo obligatorio
     */
    private void validateRequest(PurchaseRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("La solicitud de compra no puede ser nula");
        }

        // Validar ID de tarjeta
        if (request.getCardId() == null) {
            throw new IllegalArgumentException("Debe seleccionar una tarjeta");
        }

        // CA2: Validar monto (numérico, mayor a 0, máximo 2 decimales)
        if (request.getAmount() == null) {
            throw new IllegalArgumentException("El monto es obligatorio");
        }

        if (request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor a cero");
        }

        // Validar máximo 2 decimales
        if (request.getAmount().scale() > 2) {
            throw new IllegalArgumentException("El monto no puede tener más de 2 decimales");
        }

        // CA2: Validar comercio (alfanumérico, máximo 100 caracteres)
        if (request.getMerchant() == null || request.getMerchant().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del comercio es obligatorio");
        }

        if (request.getMerchant().length() > 100) {
            throw new IllegalArgumentException(
                    "El nombre del comercio no puede exceder 100 caracteres"
            );
        }

        // CA2: Validar descripción (alfanumérico, máximo 200 caracteres)
        if (request.getDescription() == null || request.getDescription().trim().isEmpty()) {
            throw new IllegalArgumentException("El concepto/descripción es obligatorio");
        }

        if (request.getDescription().length() > 200) {
            throw new IllegalArgumentException(
                    "El concepto/descripción no puede exceder 200 caracteres"
            );
        }

        LOGGER.log(Level.FINE, "Solicitud validada correctamente");
    }

    /**
     * Crea una transacción a partir de la solicitud de compra.
     * Implementa CA5.
     *
     * @param request Solicitud de compra
     * @param card Tarjeta utilizada
     * @return Transacción creada
     */
    private Transaction createTransaction(PurchaseRequest request, DebitCard card) {
        // CA5: Usar fecha y hora actual del sistema si no se proporciona
        LocalDateTime transactionDateTime = request.getDateTime() != null
                ? request.getDateTime()
                : LocalDateTime.now();

        Transaction transaction = new Transaction();
        transaction.setCardId(card.getId());
        transaction.setTransactionType(TRANSACTION_TYPE_PURCHASE); // CA5: Tipo "COMPRA"
        transaction.setAmount(request.getAmount());
        transaction.setMerchant(request.getMerchant());
        transaction.setDescription(request.getDescription());
        transaction.setDateTime(transactionDateTime);
        transaction.setStatus(TRANSACTION_STATUS_APPROVED); // CA5: Estado "APROBADA"

        return transaction;
    }

    /**
     * Formatea un valor monetario al formato COP.
     * Formato: $1.234.567 (sin decimales, separador de miles con punto)
     *
     * @param amount Cantidad a formatear
     * @return String formateado
     */
    private String formatCurrency(BigDecimal amount) {
        if (amount == null) {
            return "$0";
        }

        NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("es", "CO"));
        return formatter.format(amount);
    }
}