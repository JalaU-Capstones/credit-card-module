package com.tarjetacredito.infrastructure.config;

import com.tarjetacredito.application.services.NotificationService;
import com.tarjetacredito.application.services.SecurityService;
import com.tarjetacredito.application.usecases.EvaluarSolicitudUseCase;
import com.tarjetacredito.domain.repositories.SolicitudRepository;
import com.tarjetacredito.infrastructure.mappers.SolicitudMapper;
import com.tarjetacredito.infrastructure.persistence.DataLoader;
import com.tarjetacredito.infrastructure.persistence.InMemorySolicitudRepository;
import com.tarjetacredito.infrastructure.services.EmailNotificationService;
import com.tarjetacredito.infrastructure.services.SimpleSecurityService;

/**
 * Configuración de inyección de dependencias (Manual)
 */
public class DependencyInjection {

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