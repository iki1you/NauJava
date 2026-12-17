package ru.vladimir.config;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.Optional;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import ru.vladimir.model.User;
import ru.vladimir.service.UserService;

/** Подготавливает первый вход администратора при запуске приложения. */
@Component
public class InitialAdministrator {
    private final UserService userService;
    private final String login;
    private final String configuredPassword;

    /** Читает параметры первого администратора из окружения. */
    public InitialAdministrator(UserService userService, @Value("${ADMIN_LOGIN:admin}") String login,
            @Value("${ADMIN_PASSWORD:}") String configuredPassword) {
        this.userService = userService;
        this.login = login;
        this.configuredPassword = configuredPassword;
    }

    /** Создаёт администратора и выводит случайный пароль только если его сгенерировало приложение. */
    @PostConstruct
    public void createAccount() {
        boolean generated = configuredPassword.isBlank();
        String password = generated ? generatePassword() : configuredPassword;
        Optional<User> admin = userService.createFirstAdministrator(login, password);
        if (admin.isEmpty()) {
            return;
        }
        System.out.println("Создан администратор: " + admin.get().getLogin());
        if (generated) {
            System.out.println("Пароль первого администратора: " + password);
        }
    }

    /** Генерирует случайный пароль для запуска без настроенного значения. */
    private String generatePassword() {
        byte[] bytes = new byte[18];
        new SecureRandom().nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
