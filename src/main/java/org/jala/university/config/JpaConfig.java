package org.jala.university.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.boot.autoconfigure.domain.EntityScan;

/**
 * Legacy JPA configuration kept for compatibility.
 * The centralized repository scanning is handled by {@link ApplicationConfig}.
 * This class intentionally only declares entity scanning to avoid duplicate
 * registration of repository definitions.
 */
@Configuration
@EntityScan(basePackages = {"org.jala.university.domain.entity"})
public class JpaConfig {
    // Intentionally empty - entity scanning is declared here for environments
    // that load this configuration directly. Repositories are enabled centrally
    // in ApplicationConfig to ensure a single source of truth.
}
