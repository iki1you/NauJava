package ru.vladimir.controller;

import java.util.NoSuchElementException;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.core.convert.ConversionFailedException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.rest.core.RepositoryConstraintViolationException;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.data.rest.webmvc.support.ETagDoesntMatchException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/** Преобразование ожидаемых ошибок REST API в HTTP-ответы. */
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE + 1)
public class RestExceptionHandler extends ResponseEntityExceptionHandler {
    /** Возвращает HTTP 403 без раскрытия внутренних данных. */
    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ProblemDetail handleForbidden() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN,
                "Недостаточно прав для этого действия.");
    }

    /** Возвращает HTTP 400 при некорректных параметрах. */
    @ExceptionHandler({ IllegalArgumentException.class, ConversionFailedException.class,
            RepositoryConstraintViolationException.class })
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ProblemDetail handleBadRequest() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "Некорректные параметры запроса.");
    }

    /** Возвращает HTTP 404 для отсутствующего или недоступного ресурса. */
    @ExceptionHandler({ NoSuchElementException.class, EntityNotFoundException.class,
            ResourceNotFoundException.class })
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ProblemDetail handleNotFound() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND,
                "Запрошенный ресурс не найден.");
    }

    /** Возвращает HTTP 409 при конфликте данных или нарушении ограничений. */
    @ExceptionHandler({ DataIntegrityViolationException.class, OptimisticLockingFailureException.class })
    @ResponseStatus(HttpStatus.CONFLICT)
    public ProblemDetail handleConflict() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "Операция нарушает ограничения данных или конфликтует с их текущим состоянием.");
    }

    /** Возвращает HTTP 412 и актуальный ETag при несовпадении версии ресурса. */
    @ExceptionHandler(ETagDoesntMatchException.class)
    @ResponseStatus(HttpStatus.PRECONDITION_FAILED)
    public ResponseEntity<ProblemDetail> handlePreconditionFailed(ETagDoesntMatchException exception) {
        HttpHeaders headers = exception.getExpectedETag().addTo(new HttpHeaders());
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.PRECONDITION_FAILED,
                "Версия ресурса изменилась. Получите актуальные данные и повторите запрос.");
        return new ResponseEntity<>(problem, headers, HttpStatus.PRECONDITION_FAILED);
    }
}
