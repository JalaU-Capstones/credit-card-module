package org.jala.university.infrastructure.notification;

import org.jala.university.domain.entity.ResultCardApplication;
import org.jala.university.domain.entity.StatusResultCardApplication;
import org.jala.university.domain.repository.NotificationGateway;

import java.util.List;
/**
 * Implements the {@link NotificationGateway} port, delegating the actual
 * sending of notifications to multiple {@link NotificationSenderStrategy} instances.
 */
public final class NotificationGatewayImpl implements NotificationGateway {
    private final List<NotificationSenderStrategy> senders;

    /**
     * Creates an instance of {@code NotificationGatewayImpl} with the provided
     * list of notification senders.
     *
     * @param senders the list of available {@link NotificationSenderStrategy} implementations
     *                   (e.g., Email, SMS, In-App)
     */
    public NotificationGatewayImpl(List<NotificationSenderStrategy> senders) {
        this.senders = senders;
    }
    /**
     * Builds a clear, readable message describing the result of the client's
     * card application.
     *
     * @param result the {@link ResultCardApplication} containing all relevant data
     * @return the formatted message ready to be sent
     */
    @Override
    public String generateMessage(ResultCardApplication result) {
        String statusText = result.getStatus() == StatusResultCardApplication.APROBADA
                ? "APROBADA" : "RECHAZADA";
        return String.format(
                "Estimado/a %s (%s), su solicitud #%s para la tarjeta %s ha sido %s.",
                result.getNombre(),
                result.getIdentificacion(),
                result.getRequestNumber(),
                result.getCardType(),
                statusText
        );
    }
    /**
     * Sends the generated message through all configured communication channels.
     *
     * @param result the {@link ResultCardApplication} containing routing details
     * @param message the message content to be delivered
     */
    @Override
    public void sendNotification(ResultCardApplication result, String message) {
        for (NotificationSenderStrategy sender : senders) {
            sender.send(result, message);
        }
    }
}
