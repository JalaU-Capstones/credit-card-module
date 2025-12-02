package org.jala.university.presentation.state;

import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.enums.EstadoSolicitud;
import org.springframework.stereotype.Component;
import org.springframework.context.annotation.Scope;

import java.util.UUID;

/**
 * {@code FormularioState} manages the state of the credit card application form.
 * It holds the {@link CreditCardApplication} object being created or edited,
 * and provides utility methods to prepare for new applications or clear the state.
 * This component is designed as a singleton to maintain state across different
 * views during a user's session for a specific application process.
 */
@Component
@Scope("singleton") // Mantener singleton si se comparte entre vistas y se gestiona su ciclo de vida
public class FormularioState {

    /**
     * The current credit card application being processed or viewed.
     * It can be null if no application is currently active.
     */
    private CreditCardApplication creditCardApplication;

    /**
     * A flag indicating whether the form is in edit mode (true)
     * or new application creation mode (false).
     */
    private boolean isEditMode;

    /**
     * Retrieves the current {@link CreditCardApplication} from the state.
     *
     * @return The {@link CreditCardApplication} object, or null if none is set.
     */
    public CreditCardApplication getCreditCardApplication() {
        return creditCardApplication;
    }

    /**
     * Sets the {@link CreditCardApplication} in the state and updates the {@code isEditMode} flag.
     * If the provided application is not null and has an ID, it's considered an edit operation.
     *
     * @param application The {@link CreditCardApplication} to set. Can be null to clear the state.
     */
    public void setCreditCardApplication(final CreditCardApplication application) {
        this.creditCardApplication = application;
        // Determine if it's an edit operation based on the application having an existing ID
        this.isEditMode = (application != null && application.getId() != null);
    }

    /**
     * Checks if the form is currently in edit mode.
     *
     * @return true if an existing application is being edited, false otherwise.
     */
    public boolean isEditMode() {
        return isEditMode;
    }

    /**
     * Clears the current {@link CreditCardApplication} and resets the {@code isEditMode} flag.
     * This should be called when starting a completely new application process
     * or when an application process is finished.
     */
    public void clear() {
        this.creditCardApplication = null;
        this.isEditMode = false;
    }

    /**
     * Prepares the state for a new credit card application.
     * It creates a new {@link CreditCardApplication} instance, initializes it with
     * default values (e.g., user ID, initial status),
     * and sets it as the current application in the state.
     * The {@code isEditMode} flag will be set to false.
     *
     * @param userId The UUID of the user initiating the new application.
     */
    public void prepareForNewApplication(final UUID userId) {
        CreditCardApplication newApp = new CreditCardApplication();
        newApp.setUserId(userId);
        newApp.setStatus(EstadoSolicitud.PENDIENTE); // Usar el enum directamente
        newApp.setStarted(true); // Mark as started
        this.setCreditCardApplication(newApp); // This will also set isEditMode to false
    }
}
