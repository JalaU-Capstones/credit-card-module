package org.jala.university.domain.entity;

/**
 * Enumerates the supported document formats for attached files.
 * These formats are typically used for identification, income proof, or credit reports.
 */
public enum DocumentFormat {
    /**
     * Represents the Portable Document Format.
     */
    PDF,
    /**
     * Represents the Joint Photographic Experts Group format (common extension).
     */
    JPG,
    /**
     * Represents the Joint Photographic Experts Group format.
     */
    JPEG, // Added JPEG enum value
    /**
     * Represents the Portable Network Graphics format.
     */
    PNG,
    /**
     * Represents an unknown or unsupported format.
     */
    UNKNOWN
}
