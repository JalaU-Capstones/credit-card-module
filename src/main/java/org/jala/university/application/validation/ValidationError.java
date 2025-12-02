package org.jala.university.application.validation;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO (Data Transfer Object) para representar un error de validación.
 * <p>
 * Contiene el nombre del campo que ha fallado la validación y un mensaje descriptivo
 * del error.
 * </p>
 *
 * @author Equipo de Desarrollo - Jala University
 * @version 1.0
 * @since 2024-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ValidationError {

    /**
     * El nombre del campo que ha fallado la validación.
     */
    private String field;

    /**
     * El mensaje descriptivo del error de validación.
     */
    private String message;
}
