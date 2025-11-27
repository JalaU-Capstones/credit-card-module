package org.jala.university.application.service;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import javax.sql.DataSource;
import org.jala.university.application.dto.OperationResult;
import org.jala.university.application.exception.PurchaseProcessingException;
import org.jala.university.domain.entity.CreditCard;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.entity.Transaction;
import org.jala.university.infrastructure.persistence.dao.CreditCardApplicationDAO;
import org.jala.university.infrastructure.persistence.dao.CreditCardDAO;
import org.jala.university.infrastructure.persistence.dao.TransactionDAO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service // Spring la detectará como un Bean de servicio
public final class CreditCardServiceImpl implements CreditCardService {

  private static final double MAX_LIMIT_FACTOR = 0.5;

  private final CreditCardDAO creditCardDAO;
  private final TransactionDAO transactionDAO;
  private final DataSource dataSource;
  private final CreditCardApplicationDAO creditCardApplicationDAO;  // Agregar CreditCardApplicationDAO

  // Constructor que inyecta todas las dependencias
  @Autowired
  public CreditCardServiceImpl(final CreditCardDAO creditCardDAO,
      final TransactionDAO transactionDAO,
      final DataSource dataSource,
      final CreditCardApplicationDAO creditCardApplicationDAO) {
    this.creditCardDAO = creditCardDAO;
    this.transactionDAO = transactionDAO;
    this.dataSource = dataSource;
    this.creditCardApplicationDAO = creditCardApplicationDAO;
  }

  @Override
  public List<CreditCard> getActiveCardsByUser(final UUID userId) {
    return creditCardDAO.findByUserId(userId).stream()
        .filter(card -> "ACTIVA".equals(card.getStatus()))
        .collect(Collectors.toList());
  }

  @Override
  public BigDecimal getAvailableCredit(final UUID cardId) {
    return creditCardDAO.findById(cardId)
        .orElseThrow(() -> new PurchaseProcessingException("Card not found with id: " + cardId))
        .getAvailableCredit();
  }

  @Override
  public void validatePurchase(final UUID cardId, final BigDecimal amount)
      throws CreditCardException, InsufficientCreditException {
    final CreditCard card = creditCardDAO.findById(cardId)
        .orElseThrow(() -> new CreditCardException("Card not found with id: " + cardId));

    if (!"ACTIVA".equals(card.getStatus())) {
      throw new CreditCardException("La tarjeta no está activa.");
    }

    if (card.getExpirationDate().isBefore(LocalDate.now())) {
      throw new CreditCardException("La tarjeta está expirada.");
    }

    if (amount.compareTo(card.getAvailableCredit()) > 0) {
      throw new InsufficientCreditException("Crédito insuficiente. Disponible: "
          + card.getAvailableCredit() + ", Monto solicitado: " + amount);
    }
  }

  @Override
  public void processPurchase(final Transaction transaction) {
    Connection connection = null;
    boolean transactionStarted = false; // Bandera para rastrear si setAutoCommit(false) fue llamado
    try {
      connection = dataSource.getConnection();
      try {
        final CreditCard card = creditCardDAO.findById(transaction.getCardId())
            .orElseThrow(() -> new PurchaseProcessingException("Card not found for purchase processing."));

        // Validar la compra antes de iniciar la transacción de la base de datos
        validatePurchase(card.getId(), transaction.getAmount());

        // Solo deshabilitar auto-commit y empezar la transacción si la tarjeta se encuentra y valida
        connection.setAutoCommit(false);
        transactionStarted = true; // Marcar que la transacción ha comenzado

        final BigDecimal newAvailableCredit = card.getAvailableCredit()
            .subtract(transaction.getAmount());
        card.setAvailableCredit(newAvailableCredit);
        creditCardDAO.update(card);
        transactionDAO.save(transaction);

        connection.commit();
      } catch (final CreditCardException | InsufficientCreditException e) {
        // Estos son errores de validación o negocio, no se han realizado cambios en la DB,
        // por lo que no se necesita rollback.
        throw new PurchaseProcessingException("Error de validación o negocio durante la compra.", e);
      } catch (final PurchaseProcessingException e) {
        // Esto captura la excepción "Card not found for purchase processing." de orElseThrow
        // y otras PurchaseProcessingExceptions lanzadas internamente.
        if (transactionStarted) { // Solo hacer rollback si la transacción fue iniciada explícitamente
          try {
            connection.rollback();
          } catch (SQLException rollbackException) {
            System.err.println("Error durante el rollback: " + rollbackException.getMessage());
          }
        }
        throw e; // Relanzar la PurchaseProcessingException original
      } catch (final SQLException e) {
        // Esto captura excepciones SQL que ocurren *después* de obtener una conexión
        // (ej., durante operaciones DAO, commit o rollback).
        if (transactionStarted) { // Solo hacer rollback si la transacción fue iniciada explícitamente
          try {
            connection.rollback();
          } catch (SQLException rollbackException) {
            System.err.println("Error durante el rollback: " + rollbackException.getMessage());
          }
        }
        throw new PurchaseProcessingException("Error de base de datos durante la transacción.", e);
      } catch (final RuntimeException e) {
        // Esto captura cualquier otra RuntimeException inesperada.
        if (transactionStarted) { // Solo hacer rollback si la transacción fue iniciada explícitamente
          try {
            connection.rollback();
          } catch (SQLException rollbackException) {
            System.err.println("Error durante el rollback: " + rollbackException.getMessage());
          }
        }
        // Mensaje ajustado para coincidir con la expectativa del test
        throw new PurchaseProcessingException("Error al procesar la compra.", e);
      }
    } catch (final SQLException e) {
      // Esto captura específicamente excepciones al intentar obtener la conexión.
      throw new PurchaseProcessingException("Error al obtener la conexión de la base de datos.", e);
    } finally {
      if (connection != null) {
        try {
          connection.close();
        } catch (SQLException closeException) {
          System.err.println("Error al cerrar la conexión: " + closeException.getMessage());
        }
      }
    }
  }

  @Override
  public boolean validateCreditLimit(double currentDebt, double requestedAmount) {
    // PENDING: Implementar lógica real de validación de límite de crédito.
    // Por ahora, una implementación dummy que siempre permite la operación.
    return true;
  }

  @Override
  public double calculateMaxLimit(double monthlyIncome) {
    // PENDING: Implementar lógica real para calcular el límite máximo de crédito.
    // Por ahora, una implementación dummy.
    return monthlyIncome * MAX_LIMIT_FACTOR; // Ejemplo: 50% del ingreso mensual
  }

  @Override
  public OperationResult submitRequest(CreditCardApplication application) {
    // PENDING: Implementar lógica real para enviar la solicitud de tarjeta de crédito.
    // Por ahora, una implementación dummy que devuelve un resultado de éxito.
    System.out.println("Solicitud de tarjeta de crédito enviada: " + application.getId());
    return OperationResult.success("Solicitud enviada exitosamente (PENDING de implementación real).");
  }

  @Override
  public void saveWithDocuments(CreditCardApplication application) {
    // PENDING: Implementar lógica real para guardar la solicitud con documentos adjuntos.
    // Por ahora, una implementación dummy.
    System.out.println("Solicitud de tarjeta de crédito guardada con documentos: " + application.getId());
  }

  @Override
  public void updateCreditCardApplication(CreditCardApplication application) {
    // Buscar la solicitud existente en el repositorio
    CreditCardApplication existingApplication = creditCardApplicationDAO.findById(application.getId())
        .orElseThrow(() -> new PurchaseProcessingException("La solicitud de tarjeta no fue "
            + "encontrada para actualizar."));

    // Validar que el límite de crédito sea válido
    if (application.getCreditLimit() <= 0) {
      throw new IllegalArgumentException("El límite de crédito debe ser un valor positivo.");
    }

    // Actualizar los campos de la solicitud
    existingApplication.setCreditLimit(application.getCreditLimit());
    existingApplication.setStatus(application.getStatus());  // Si el estado también se actualiza
    existingApplication.setMonthlyIncome(application.getMonthlyIncome());  // Ejemplo

    // Guardar la solicitud actualizada
    creditCardApplicationDAO.update(existingApplication);

    // Opcionalmente, agregar alguna lógica después de la actualización
    System.out.println("Solicitud de tarjeta actualizada con éxito: " + application.getId());
  }

}
