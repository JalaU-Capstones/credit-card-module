package org.jala.university.application.service;

import java.util.List;
import org.jala.university.domain.entity.ResultCardApplication;
import org.jala.university.domain.repository.NotificationGateway;
import org.springframework.stereotype.Component;

/**
 * Implements the {@link NotificationGateway} port from the domain layer.
 * This class acts as a dispatcher, delegating the actual sending of notifications
 * to a list of configured sender strategies (e.g., for SMS, Email, In-App).
 * This class is designed for extension and is not final.
 */
@Component
public class NotificationGatewayImpl implements NotificationGateway {
    private final List<NotificationSenderStrategy> senders;

    /**
     * Creates an instance of {@code NotificationGatewayImpl}.
     * This method can be overridden by subclasses if customization is required.
     *
     * @param senders A list of available {@link NotificationSenderStrategy} implementations.
     *                This allows the gateway to send notifications through multiple channels.
     */
    public NotificationGatewayImpl(final List<NotificationSenderStrategy> senders) {
        this.senders = senders;
    }

    /**
     * Builds a clear, human-readable message describing the result of the client's card application.
     * This method can be overridden by subclasses if customization is required.
     *
     * @param result The {@link ResultCardApplication} containing all relevant data.
     * @return The formatted message string ready to be sent.
     */
    @Override
    public String generateMessage(final ResultCardApplication result) {
        // Use the enum's name directly, which will be "APROBADA" or "RECHAZADA".
        String statusText = result.getStatus().name();
        return String.format(
                "Estimado/a %s (id: %s), su solicitud de tarjeta %s con número de solicitud #%s ha sido %s.",
                result.getNombre(),
                result.getIdentificacion(),
                result.getCardType().toString(), // Assuming CardType has a nice toString()
                result.getRequestNumber(),
                statusText
        );
    }

    /**
     * Sends the generated message through all configured communication channels by iterating
     * through the list of sender strategies.
     * This method can be overridden by subclasses if customization is required.
     *
     * @param result  The {@link ResultCardApplication} containing routing details (like userId).
     * @param message The message content to be delivered.
     */
    @Override
    public void sendNotification(final ResultCardApplication result, final String message) {
        for (NotificationSenderStrategy sender : senders) {
            sender.send(result, message);
        }
    }
}
