package ru.vladimir.service;

import java.nio.charset.StandardCharsets;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import ru.vladimir.dto.UserRequest;
import ru.vladimir.model.Role;
import ru.vladimir.model.User;
import ru.vladimir.repository.UserRepository;

/** Проверка полей учётной записи, уникальности логина и хеширование паролей. */
@Service
@Transactional
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /** Получает зависимости, которые Spring передаёт при создании объекта. */
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /** Находит пользователя по логину после удаления пробелов по краям. */
    public Optional<User> findByUsername(String username) {
        return userRepository.findByLogin(username.trim());
    }

    /** Проверяет поля и уникальность логина, хеширует пароль и сохраняет пользователя. */
    public User addUser(UserRequest request) {
        return addUser(request, Role.USER);
    }

    /** Создаёт первого администратора отдельной записью, если в базе ещё нет этой роли. */
    public Optional<User> createFirstAdministrator(String login, String password) {
        if (userRepository.existsByRole(Role.ADMIN)) {
            return Optional.empty();
        }
        String adminLogin = login.trim();
        if (userRepository.findByLogin(adminLogin).isPresent()) {
            throw new IllegalStateException("Логин первого администратора занят. Задайте свободный ADMIN_LOGIN.");
        }
        UserRequest request = new UserRequest(adminLogin, "Администратор", "Системы", password);
        return Optional.of(addUser(request, Role.ADMIN));
    }

    /** Создаёт учётную запись с выбранной сервисом ролью. */
    private User addUser(UserRequest request, Role role) {
        String login = request.login();
        if (login != null) {
            login = login.trim();
        }
        validateUser(login, request.firstName(), request.lastName());
        checkLogin(login, null);
        User user = new User();
        user.setLogin(login);
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setPasswordHash(encodePassword(request.password()));
        user.setRole(role);
        return userRepository.save(user);
    }

    /** Изменяет указанные поля пользователя; отсутствующий пароль сохраняет прежний хеш. */
    public User updateUser(Long id, UserRequest request, boolean partial) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("User not found: " + id));
        if (request.password() != null) {
            user.setPasswordHash(encodePassword(request.password()));
        }
        if (!partial || request.login() != null) {
            String login = request.login();
            if (login != null) {
                login = login.trim();
            }
            user.setLogin(login);
        }
        if (!partial || request.firstName() != null) {
            user.setFirstName(request.firstName());
        }
        if (!partial || request.lastName() != null) {
            user.setLastName(request.lastName());
        }
        validateUser(user.getLogin(), user.getFirstName(), user.getLastName());
        checkLogin(user.getLogin(), id);
        return userRepository.save(user);
    }

    /** Возвращает учётные записи для таблицы администратора. */
    @Transactional(readOnly = true)
    public List<User> findAll() {
        return userRepository.findAllByOrderById();
    }

    /** Находит учётную запись по ID или сообщает об отсутствии. */
    @Transactional(readOnly = true)
    public User findById(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Пользователь не найден."));
    }

    /** Отклоняет логин, занятый другой учётной записью. */
    private void checkLogin(String login, Long userId) {
        Optional<User> existing = userRepository.findByLogin(login);
        if (existing.isPresent() && !existing.get().getId().equals(userId)) {
            throw new IllegalArgumentException("Пользователь с таким логином уже существует.");
        }
    }

    /** Проверяет обязательные поля пользователя и допустимую длину строк. */
    private void validateUser(String login, String firstName, String lastName) {
        if (!StringUtils.hasText(login) || !StringUtils.hasText(firstName) || !StringUtils.hasText(lastName)) {
            throw new IllegalArgumentException("Заполните логин, имя и фамилию.");
        }
        if (login.length() > 50 || firstName.length() > 100 || lastName.length() > 100) {
            throw new IllegalArgumentException("Логин должен содержать до 50 символов, имя и фамилия — до 100.");
        }
    }

    /** Проверяет непустой пароль и ограничение BCrypt в 72 байта UTF-8, затем хеширует его. */
    private String encodePassword(String password) {
        if (password == null || password.isBlank()
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("Пароль обязателен и должен содержать не более 72 байт UTF-8.");
        }
        return passwordEncoder.encode(password);
    }
}
