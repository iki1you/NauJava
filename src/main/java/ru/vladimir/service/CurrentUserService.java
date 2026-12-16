package ru.vladimir.service;

import java.util.Optional;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import ru.vladimir.model.User;
import ru.vladimir.model.AppUserDetails;
import ru.vladimir.repository.UserRepository;

/** Находит пользователя, который выполнил вход в систему. */
@Service
public class CurrentUserService {
    private final UserRepository userRepository;

    /** Получает зависимости, которые Spring передаёт при создании объекта. */
    public CurrentUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /** Получает учётную запись по ID из текущей сессии. */
    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken
                || !(authentication.getPrincipal() instanceof AppUserDetails)) {
            throw new AccessDeniedException("Необходимо войти в систему.");
        }

        AppUserDetails details = (AppUserDetails) authentication.getPrincipal();
        Optional<User> user = userRepository.findById(details.getUserId());
        if (user.isEmpty()) {
            throw new AccessDeniedException("Учётная запись не найдена. Войдите в систему заново.");
        }
        return user.get();
    }
}
