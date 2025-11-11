package org.jala.university.config;

import org.jala.university.domain.entity.CreditCardApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApplicationConfig {

    /**
     * Creates and provides a CreditCardApplication bean.
     * This method is intended for Spring's dependency injection and should not be overridden.
     *
     * @return a new instance of CreditCardApplication
     */
    @Bean
    public CreditCardApplication creditCardApplication() {
        return new CreditCardApplication();
    }
}
