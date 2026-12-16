package ru.vladimir.controller;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import ru.vladimir.model.User;
import ru.vladimir.service.CurrentUserService;

/** Передаёт текущего пользователя в меню защищённых страниц. */
@ControllerAdvice(assignableTypes = { ProjectPageController.class, TaskPageController.class,
        HomePageController.class, AdminPageController.class })
public class PageNavigationAdvice {
    private final CurrentUserService currentUserService;

    /** Получает зависимости, которые Spring передаёт при создании объекта. */
    public PageNavigationAdvice(CurrentUserService currentUserService) {
        this.currentUserService = currentUserService;
    }

    /** Добавляет вошедшего пользователя в модель верхнего меню. */
    @ModelAttribute("currentUser")
    public User currentUser() {
        return currentUserService.getCurrentUser();
    }
}
