package org.jala.university.infrastructure.util;

import java.io.IOException;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

/**
 * Utility for logging application events.
 * This is a final class to prevent extension.
 */
public final class LoggerUtil {

    private static final Logger LOGGER = Logger.getLogger(LoggerUtil.class.getName());
    private static final String LOG_FILE = "log_operations.log";

    static {
        try {
            FileHandler fileHandler = new FileHandler(LOG_FILE, true);
            fileHandler.setFormatter(new SimpleFormatter());
            LOGGER.addHandler(fileHandler);
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Failed to set up logger", e);
        }
    }

    /**
     * Private constructor to prevent instantiation.
     */
    private LoggerUtil() {
        // Utility class
    }

    /**
     * Logs an informational message.
     *
     * @param message The message to log.
     */
    public static void logInfo(String message) {
        LOGGER.log(Level.INFO, message);
    }

    /**
     * Logs a warning message.
     *
     * @param message The message to log.
     */
    public static void logWarning(String message) {
        LOGGER.log(Level.WARNING, message);
    }

    /**
     * Logs a severe error message.
     *
     * @param message The message to log.
     * @param thrown  The exception to log.
     */
    public static void logSevere(String message, Throwable thrown) {
        LOGGER.log(Level.SEVERE, message, thrown);
    }
}
