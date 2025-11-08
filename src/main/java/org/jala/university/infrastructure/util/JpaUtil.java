package org.jala.university.infrastructure.util;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

/**
 * Utility class for managing the JPA {@link EntityManagerFactory} and providing {@link EntityManager} instances.
 * This class ensures that a single {@code EntityManagerFactory} is used throughout the application.
 */
public final class JpaUtil {

    private static final String PERSISTENCE_UNIT_NAME = "default";
    private static EntityManagerFactory emf;

    /**
     * Private constructor to prevent instantiation of this utility class.
     */
    private JpaUtil() {
    }

    /**
     * Provides a new {@link EntityManager} instance from the singleton {@link EntityManagerFactory}.
     *
     * @return A new {@code EntityManager} instance.
     */
    public static EntityManager getEntityManager() {
        if (emf == null) {
            emf = Persistence.createEntityManagerFactory(PERSISTENCE_UNIT_NAME);
        }
        return emf.createEntityManager();
    }

    /**
     * Closes the singleton {@link EntityManagerFactory} to release its resources.
     * This should be called when the application is shutting down.
     */
    public static void close() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }
}
