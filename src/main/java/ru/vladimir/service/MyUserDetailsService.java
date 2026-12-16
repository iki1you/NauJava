package ru.vladimir.service;

import org.jspecify.annotations.NullMarked;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;
import ru.vladimir.model.User;
import ru.vladimir.model.AppUserDetails;

/** Загрузка учётной записи для проверки входа Spring Security. */
@Component
@NullMarked
public class MyUserDetailsService implements UserDetailsService {
    private final UserService userService;

    /** Получает зависимости, которые Spring передаёт при создании объекта. */
    public MyUserDetailsService(UserService userService) {
        this.userService = userService;
    }

    /** Находит пользователя по логину для проверки пароля при входе. */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User appUser = userService.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        return new AppUserDetails(appUser);
    }
}
