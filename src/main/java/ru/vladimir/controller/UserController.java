package ru.vladimir.controller;

import java.net.URI;

import org.springframework.data.rest.webmvc.RepositoryRestController;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import ru.vladimir.dto.UserRequest;
import ru.vladimir.model.User;
import ru.vladimir.service.UserService;

/** Создание и изменение пользователей через сервис с проверкой полей и хешированием пароля. */
@RepositoryRestController
public class UserController {
    private final UserService userService;

    /** Получает зависимости, которые Spring передаёт при создании объекта. */
    public UserController(UserService userService) {
        this.userService = userService;
    }

    /** Возвращает созданного пользователя и заголовок Location с адресом ресурса. */
    @PostMapping("/users")
    public ResponseEntity<User> create(@RequestBody UserRequest request) {
        User savedUser = userService.addUser(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(savedUser.getId()).toUri();
        return ResponseEntity.created(location).body(savedUser);
    }

    /** Частично изменяет только переданные поля пользователя. */
    @PatchMapping("/users/{id}")
    public ResponseEntity<User> patch(@PathVariable("id") Long id, @RequestBody UserRequest request) {
        return ResponseEntity.ok(userService.updateUser(id, request, true));
    }

    /** Заменяет поля пользователя с сохранением прежнего пароля, если новый не передан. */
    @PutMapping("/users/{id}")
    public ResponseEntity<User> replace(@PathVariable("id") Long id, @RequestBody UserRequest request) {
        return ResponseEntity.ok(userService.updateUser(id, request, false));
    }
}
