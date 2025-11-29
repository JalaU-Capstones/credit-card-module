package org.jala.university.config;

import org.jala.university.application.mapper.SolicitudMapper;
import org.jala.university.application.service.CardService;
import org.jala.university.application.service.CardServiceImpl;
import org.jala.university.application.service.EmailNotificationService;
import org.jala.university.application.service.NotificationService;
import org.jala.university.application.service.SecurityService;
import org.jala.university.application.service.SimpleSecurityService;
import org.jala.university.application.usecases.EvaluarSolicitudUseCase;
import org.jala.university.domain.repository.CardRepository;
import org.jala.university.domain.repository.InMemoryCardRepository;
import org.jala.university.domain.repository.InMemorySolicitudRepository;
import org.jala.university.domain.repository.SolicitudRepository;
import org.jala.university.infrastructure.persistence.dao.CreditCardApplicationDAO;

/**
 * Configuración de inyección de dependencias (Manual).
 */
public final class DependencyInjection {

    private static DependencyInjection instance;

    private final SolicitudRepository solicitudRepository;
    private final SecurityService securityService;
    private final NotificationService notificationService;
    private final CardRepository cardRepository;
    private final CardService cardService;
    private final SolicitudMapper solicitudMapper;
    private final EvaluarSolicitudUseCase evaluarSolicitudUseCase;
    private final CreditCardApplicationDAO creditCardApplicationDAO;

    private DependencyInjection() {
        // Crear instancias de infraestructura
        this.solicitudRepository = new InMemorySolicitudRepository();
        this.securityService = new SimpleSecurityService();
        this.notificationService = new EmailNotificationService();
        this.cardRepository = new InMemoryCardRepository();
        this.creditCardApplicationDAO = new InMemoryCreditCardApplicationDAO();
        this.cardService = new CardServiceImpl(cardRepository, creditCardApplicationDAO);
        this.solicitudMapper = new SolicitudMapper();

        // Crear caso de uso con dependencias inyectadas
        this.evaluarSolicitudUseCase = new EvaluarSolicitudUseCase(
                solicitudRepository,
                securityService,
                notificationService,
                cardService,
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

    public SecurityService getSecurityService() {
        return securityService;
    }

    public SolicitudRepository getSolicitudRepository() {
        return solicitudRepository;
    }
}
