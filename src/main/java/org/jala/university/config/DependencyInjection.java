package org.jala.university.config;

import org.jala.university.application.service.NotificationService;
import org.jala.university.application.usecases.EvaluarSolicitudUseCase;
import org.jala.university.domain.repository.SolicitudRepository; // Corrected import
import org.jala.university.application.mapper.SolicitudMapper;
import org.jala.university.domain.repository.InMemorySolicitudRepository;
import org.jala.university.application.service.EmailNotificationService;
import org.jala.university.application.service.SimpleSecurityService;
import org.jala.university.application.service.SecurityService; // Added import

/**
 * Configuración de inyección de dependencias (Manual).
 */
public final class DependencyInjection {

    private static DependencyInjection instance;

    private final SolicitudRepository solicitudRepository;
    private final SecurityService securityService; // Corrected type
    private final NotificationService notificationService; // Corrected type
    private final SolicitudMapper solicitudMapper;
    private final EvaluarSolicitudUseCase evaluarSolicitudUseCase;

    private DependencyInjection() {
        // Crear instancias de infraestructura
        this.solicitudRepository = new InMemorySolicitudRepository();
        this.securityService = new SimpleSecurityService();
        this.notificationService = new EmailNotificationService();
        this.solicitudMapper = new SolicitudMapper();

        // Crear caso de uso con dependencias inyectadas
        this.evaluarSolicitudUseCase = new EvaluarSolicitudUseCase(
                solicitudRepository,
                securityService,
                notificationService,
                solicitudMapper
        );
    }

    public static DependencyInjection getInstance() {
        if (instance == null) {
            instance = new DependencyInjection();
        }
        return instance;
    }

    // Getters
    public EvaluarSolicitudUseCase getEvaluarSolicitudUseCase() {
        return evaluarSolicitudUseCase;
    }

    public SecurityService getSecurityService() { // Corrected type
        return securityService;
    }

    public SolicitudRepository getSolicitudRepository() {
        return solicitudRepository;
    }
}
