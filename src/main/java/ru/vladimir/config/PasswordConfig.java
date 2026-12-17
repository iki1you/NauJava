package ru.vladimir.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/** Настройка BCrypt для хранения хешей паролей. */
@Configuration
public class PasswordConfig {
    /** Создаёт BCrypt с трудоёмкостью 12 для хеширования и проверки паролей. */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }
}
