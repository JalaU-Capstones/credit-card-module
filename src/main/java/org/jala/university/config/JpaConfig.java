package org.jala.university.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.boot.autoconfigure.domain.EntityScan;

@Configuration
@EnableJpaRepositories(basePackages = {"org.jala.university.domain.repository",
        "org.jala.university.infrastructure.persistence"})
@EntityScan(basePackages = {"org.jala.university.domain.entity"})
public class JpaConfig {
    // Esta clase no necesita métodos adicionales a menos que haya configuraciones JPA más avanzadas.
}
