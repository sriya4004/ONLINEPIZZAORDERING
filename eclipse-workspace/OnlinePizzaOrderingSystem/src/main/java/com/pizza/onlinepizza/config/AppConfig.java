package com.pizza.onlinepizza.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * Application-wide bean configuration.
 *
 * <p>Provides a {@link BCryptPasswordEncoder} bean for secure password hashing.
 * BCrypt automatically salts each hash, making stored passwords resistant to
 * rainbow-table and brute-force attacks.
 *
 * <p>Requires {@code spring-security-crypto} on the classpath.
 * Add the following to pom.xml if not already present:
 * <pre>
 * &lt;dependency&gt;
 *     &lt;groupId&gt;org.springframework.security&lt;/groupId&gt;
 *     &lt;artifactId&gt;spring-security-crypto&lt;/artifactId&gt;
 * &lt;/dependency&gt;
 * </pre>
 *
 * US-001 : Customer Registration
 */
@Configuration
public class AppConfig {

    /**
     * Creates a BCryptPasswordEncoder with the default cost factor (strength = 10).
     *
     * @return a configured {@link BCryptPasswordEncoder} instance
     */
    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
