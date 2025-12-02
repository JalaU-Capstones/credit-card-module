package org.jala.university.domain.entity;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal; // Import for BigDecimal
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull; // Import for assertNull

/**
 * Unit tests for the {@link CreditCardApplication} entity (formerly Solicitud).
 */
public class SolicitudTest { // Keep file name as SolicitudTest.java as per instructions

    /**
     * Test para crear una CreditCardApplication con datos válidos usando el builder.
     * Adapta el test original de Solicitud a la nueva entidad.
     */
    @Test
    void createCreditCardApplication_withValidData_shouldCreateApplicationSuccessfully() {
        // Arrange
        UUID id = UUID.randomUUID();
        String fullName = "TestName"; // Corresponds to 'nombre'
        String documentNumber = "12345678"; // Corresponds to 'identificacion'
        String email = "test@example.com"; // Corresponds to 'correo'
        Double monthlyIncome = 5000.0; // Corresponds to 'ingresos'
        String employmentStatus = "Developer"; // Corresponds to 'ocupacion'
        String addressStreet = "123 Main St"; // Corresponds to 'direccion'
        String phoneNumber = "555-1234"; // Corresponds to 'contacto'

        // Act
        CreditCardApplication application = CreditCardApplication.builder()
                .id(id)
                .fullName(fullName)
                .documentNumber(documentNumber)
                .email(email)
                .monthlyIncome(monthlyIncome)
                .employmentStatus(employmentStatus)
                .addressStreet(addressStreet)
                .phoneNumber(phoneNumber)
                .build();

        // Assert
        assertNotNull(application);
        assertEquals(id, application.getId());
        assertEquals(fullName, application.getFullName());
        assertEquals(documentNumber, application.getDocumentNumber());
        assertEquals(email, application.getEmail());
        assertEquals(monthlyIncome, application.getMonthlyIncome());
        assertEquals(employmentStatus, application.getEmploymentStatus());
        assertEquals(addressStreet, application.getAddressStreet());
        assertEquals(phoneNumber, application.getPhoneNumber());
    }

    /**
     * Test para crear una CreditCardApplication sin ID predefinido.
     * Adapta el test original de Solicitud a la nueva entidad.
     * Nota: CreditCardApplication no genera ID automáticamente en el constructor/builder,
     * esto es manejado por JPA al persistir.
     */
    @Test
    void createCreditCardApplication_withoutId_shouldCreateApplicationWithNullIdInitially() {
        // Arrange
        String fullName = "TestUser2";
        String documentNumber = "87654321";
        String email = "user@example.com";
        Double monthlyIncome = 8000.0;
        String employmentStatus = "Manager";
        String addressStreet = "456 Oak Ave";
        String phoneNumber = "555-5678";

        // Act
        CreditCardApplication application = CreditCardApplication.builder()
                .fullName(fullName)
                .documentNumber(documentNumber)
                .email(email)
                .monthlyIncome(monthlyIncome)
                .employmentStatus(employmentStatus)
                .addressStreet(addressStreet)
                .phoneNumber(phoneNumber)
                .build();

        // Assert
        assertNotNull(application);
        assertNull(application.getId()); // ID should be null until persisted by JPA
        assertEquals(fullName, application.getFullName());
        assertEquals(documentNumber, application.getDocumentNumber());
        assertEquals(email, application.getEmail());
        assertEquals(monthlyIncome, application.getMonthlyIncome());
        assertEquals(employmentStatus, application.getEmploymentStatus());
        assertEquals(addressStreet, application.getAddressStreet());
        assertEquals(phoneNumber, application.getPhoneNumber());
    }
}
