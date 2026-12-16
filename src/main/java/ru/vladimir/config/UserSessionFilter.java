package ru.vladimir.config;

import java.io.IOException;
import java.util.Optional;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.web.filter.OncePerRequestFilter;
import ru.vladimir.model.AppUserDetails;
import ru.vladimir.model.User;
import ru.vladimir.repository.UserRepository;

/** Завершает старую сессию после изменения логина, пароля или роли. */
public class UserSessionFilter extends OncePerRequestFilter {
    private final UserRepository userRepository;

    /** Получает зависимости, которые Spring передаёт при создании объекта. */
    public UserSessionFilter(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /** Проверяет существование и актуальность учётной записи перед продолжением запроса. */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
            FilterChain chain) throws ServletException, IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof AppUserDetails) {
            AppUserDetails details = (AppUserDetails) authentication.getPrincipal();
            Optional<User> user = userRepository.findById(details.getUserId());
            if (user.isEmpty() || !details.matchesUser(user.get())) {
                new SecurityContextLogoutHandler().logout(request, response, authentication);
            }
        }
        chain.doFilter(request, response);
    }

}
