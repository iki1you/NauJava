package ru.vladimir.controller;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import ru.vladimir.dto.UserRequest;
import ru.vladimir.dto.UserForm;
import ru.vladimir.service.UserService;

/** Страницы регистрации и входа с сообщениями об ошибках. */
@Controller
public class RegistrationController {
    private final UserService userService;

    /** Получает зависимости, которые Spring передаёт при создании объекта. */
    public RegistrationController(UserService userService) {
        this.userService = userService;
    }

    /** Открывает форму входа. */
    @GetMapping("/login")
    public String login() {
        return "login";
    }

    /** Открывает пустую форму регистрации. */
    @GetMapping("/registration")
    public String registration(Model model) {
        model.addAttribute("userForm", new UserForm());
        return "registration";
    }

    /** Регистрирует пользователя; при ошибке сохраняет текстовые поля и очищает пароль. */
    @PostMapping("/registration")
    public String addUser(@ModelAttribute("userForm") UserForm form, Model model) {
        try {
            userService.addUser(new UserRequest(form.getLogin(), form.getFirstName(), form.getLastName(), form.getPassword()));
            return "redirect:/login";
        } catch (IllegalArgumentException exception) {
            model.addAttribute("message", exception.getMessage());
        } catch (DataIntegrityViolationException exception) {
            model.addAttribute("message", "Пользователь с таким логином уже существует.");
        }
        form.setPassword(null);
        return "registration";
    }
}
