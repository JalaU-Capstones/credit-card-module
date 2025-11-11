package org.jala.university.infrastructure.config;

import org.jala.university.application.services.NotificationService;
import org.jala.university.application.services.SecurityService;
import org.jala.university.application.usecases.EvaluarSolicitudUseCase;
import org.jala.university.domain.repositories.SolicitudRepository;
import org.jala.university.infrastructure.mappers.SolicitudMapper;
import org.jala.university.infrastructure.persistence.DataLoader;
import org.jala.university.infrastructure.persistence.InMemorySolicitudRepository;
import org.jala.university.infrastructure.services.EmailNotificationService;
import org.jala.university.infrastructure.services.SimpleSecurityService;

/**
 * Configuración de inyección de dependencias (Manual).
 */
public final class DependencyInjection {

    private static DependencyInjection instance;

    private final SolicitudRepository solicitudRepository;
    private final SecurityService securityService;
    private final NotificationService notificationService;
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

        // Cargar datos de prueba
        cargarDatosPrueba();
    }

    public static DependencyInjection getInstance() {
        if (instance == null) {
            instance = new DependencyInjection();
        }
        return instance;
    }

    private void cargarDatosPrueba() {
        DataLoader.cargarSolicitudesPrueba()
                .forEach(solicitudRepository::save);

        System.out.println("✅ Datos de prueba cargados exitosamente");
    }

    // Getters
    public EvaluarSolicitudUseCase getEvaluarSolicitudUseCase() {
        return evaluarSolicitudUseCase;
    }

    public SecurityService getSecurityService() {
        return securityService;
    }

    public SolicitudRepository getSolicitudRepository() {
        return solicitudRepository;
    }
}
