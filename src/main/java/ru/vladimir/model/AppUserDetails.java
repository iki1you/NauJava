package ru.vladimir.model;

import java.util.List;

import org.springframework.security.core.authority.SimpleGrantedAuthority;

/** Данные входа с постоянным ID пользователя. */
public class AppUserDetails extends org.springframework.security.core.userdetails.User {
    private final Long userId;
    private final String passwordHash;
    private final Role role;

    /** Сохраняет постоянный ID, логин, хеш пароля и роль вошедшего пользователя. */
    public AppUserDetails(User user) {
        super(user.getLogin(), user.getPasswordHash(),
                List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name())));
        userId = user.getId();
        passwordHash = user.getPasswordHash();
        role = user.getRole();
    }

    /** Возвращает постоянный идентификатор пользователя в сессии. */
    public Long getUserId() {
        return userId;
    }

    /** Сравнивает данные сессии с текущей учётной записью. */
    public boolean matchesUser(User user) {
        return getUsername().equals(user.getLogin())
                && passwordHash.equals(user.getPasswordHash()) && role == user.getRole();
    }
}
