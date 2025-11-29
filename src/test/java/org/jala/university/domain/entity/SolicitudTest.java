package org.jala.university.domain.entity;

import org.junit.jupiter.api.Test;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Unit tests for the {@link Solicitud} record.
 */
public class SolicitudTest {

    @Test
    void createSolicitud_withValidData_shouldCreateSolicitudSuccessfully() {
        // Arrange
        UUID id = UUID.randomUUID();
        String nombre = "TestName";
        String identificacion = "12345678";
        String correo = "test@example.com";
        double ingresos = 5000.0;
        String ocupacion = "Developer";
        String direccion = "123 Main St";
        String contacto = "555-1234";

        // Act
        Solicitud solicitud = new Solicitud(id, nombre, identificacion, correo, ingresos, ocupacion, direccion, contacto);

        // Assert
        assertNotNull(solicitud);
        assertEquals(id, solicitud.id());
        assertEquals(nombre, solicitud.nombre());
        assertEquals(identificacion, solicitud.identificacion());
        assertEquals(correo, solicitud.correo());
        assertEquals(ingresos, solicitud.ingresos());
        assertEquals(ocupacion, solicitud.ocupacion());
        assertEquals(direccion, solicitud.direccion());
        assertEquals(contacto, solicitud.contacto());
    }

    @Test
    void createSolicitud_withoutId_shouldCreateSolicitudWithGeneratedIdSuccessfully() {
        // Arrange
        String nombre = "TestUser2";
        String identificacion = "87654321";
        String correo = "user@example.com";
        double ingresos = 8000.0;
        String ocupacion = "Manager";
        String direccion = "456 Oak Ave";
        String contacto = "555-5678";

        // Act
        Solicitud solicitud = new Solicitud(nombre, identificacion, correo, ingresos, ocupacion, direccion, contacto);

        // Assert
        assertNotNull(solicitud);
        assertNotNull(solicitud.id()); // Verify that an ID was generated
        assertEquals(nombre, solicitud.nombre());
        assertEquals(identificacion, solicitud.identificacion());
        assertEquals(correo, solicitud.correo());
        assertEquals(ingresos, solicitud.ingresos());
        assertEquals(ocupacion, solicitud.ocupacion());
        assertEquals(direccion, solicitud.direccion());
        assertEquals(contacto, solicitud.contacto());
    }
}
