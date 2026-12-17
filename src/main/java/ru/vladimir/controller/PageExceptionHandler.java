package ru.vladimir.controller;

import java.util.NoSuchElementException;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/** Сообщения об ошибках для страниц проектов и задач. */
@ControllerAdvice(assignableTypes = { ProjectPageController.class, TaskPageController.class,
        HomePageController.class, AdminPageController.class })
@Order(Ordered.HIGHEST_PRECEDENCE)
public class PageExceptionHandler {
    /** Показывает страницу HTTP 404. */
    @ExceptionHandler(NoSuchElementException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String notFound(Model model) {
        model.addAttribute("message", "Запрошенные данные не найдены.");
        return "page-error";
    }

    /** Показывает страницу HTTP 403. */
    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String forbidden(Model model) {
        model.addAttribute("message", "Недостаточно прав для этого действия.");
        return "page-error";
    }

    /** Показывает понятную пользователю ошибку HTTP 400. */
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String badRequest(IllegalArgumentException exception, Model model) {
        model.addAttribute("message", exception.getMessage());
        return "page-error";
    }

    /** Сообщает о неверном типе параметра без технических подробностей. */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String invalidParameter(Model model) {
        model.addAttribute("message", "Проверьте параметры запроса.");
        return "page-error";
    }

    /** Просит обновить данные после конфликта одновременных изменений. */
    @ExceptionHandler({ DataIntegrityViolationException.class, OptimisticLockingFailureException.class })
    @ResponseStatus(HttpStatus.CONFLICT)
    public String conflict(Model model) {
        model.addAttribute("message", "Данные изменились. Обновите страницу и повторите действие.");
        return "page-error";
    }
}
