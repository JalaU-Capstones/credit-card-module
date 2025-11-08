package org.jala.university;

/**
 * Singleton class to hold application-wide context information, such as the selected card type.
 */
public final class ApplicationContext {
    private static ApplicationContext instance;
    private String cardType;

    /**
     * Private constructor to enforce the Singleton pattern.
     */
    private ApplicationContext() {
    }

    /**
     * Returns the singleton instance of the {@code ApplicationContext}.
     *
     * @return The singleton instance.
     */
    public static synchronized ApplicationContext getInstance() {
        if (instance == null) {
            instance = new ApplicationContext();
        }
        return instance;
    }

    /**
     * Gets the currently selected card type.
     *
     * @return The card type (e.g., "Crédito", "Débito").
     */
    public String getCardType() {
        return cardType;
    }

    /**
     * Sets the selected card type.
     *
     * @param type The card type to set.
     */
    public void setCardType(final String type) {
        this.cardType = type;
    }
}
