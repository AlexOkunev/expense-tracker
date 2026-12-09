package com.expensetracker.config;

import com.expensetracker.category.api.CategoryAlreadyExistsException;
import com.expensetracker.category.api.CategoryInUseException;
import com.expensetracker.category.api.CategoryNotFoundException;
import com.expensetracker.transaction.api.InvalidDateRangeException;
import com.expensetracker.transaction.api.TransactionNotFoundException;
import com.expensetracker.user.api.EmailAlreadyUsedException;
import com.expensetracker.user.api.UserNotFoundException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.validation.method.ParameterErrors;
import org.springframework.validation.method.ParameterValidationResult;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Единый формат ошибок API — RFC 9457 {@link ProblemDetail}.
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(EmailAlreadyUsedException.class)
    ProblemDetail handleEmailAlreadyUsed(EmailAlreadyUsedException e) {
        return problem(HttpStatus.CONFLICT, "Email уже используется", e.getMessage());
    }

    @ExceptionHandler(UserNotFoundException.class)
    ProblemDetail handleUserNotFound(UserNotFoundException e) {
        return problem(HttpStatus.NOT_FOUND, "Пользователь не найден", e.getMessage());
    }

    @ExceptionHandler(CategoryNotFoundException.class)
    ProblemDetail handleCategoryNotFound(CategoryNotFoundException e) {
        return problem(HttpStatus.NOT_FOUND, "Категория не найдена", e.getMessage());
    }

    @ExceptionHandler(CategoryAlreadyExistsException.class)
    ProblemDetail handleCategoryAlreadyExists(CategoryAlreadyExistsException e) {
        return problem(HttpStatus.CONFLICT, "Категория уже существует", e.getMessage());
    }

    @ExceptionHandler(CategoryInUseException.class)
    ProblemDetail handleCategoryInUse(CategoryInUseException e) {
        return problem(HttpStatus.CONFLICT, "Категория используется", e.getMessage());
    }

    @ExceptionHandler(TransactionNotFoundException.class)
    ProblemDetail handleTransactionNotFound(TransactionNotFoundException e) {
        return problem(HttpStatus.NOT_FOUND, "Транзакция не найдена", e.getMessage());
    }

    @ExceptionHandler(InvalidDateRangeException.class)
    ProblemDetail handleInvalidDateRange(InvalidDateRangeException e) {
        ProblemDetail body = problem(HttpStatus.BAD_REQUEST, "Ошибка валидации", e.getMessage());
        body.setProperty("errors", Map.of("from", "должна быть не позже даты окончания"));
        return body;
    }

    @ExceptionHandler(AuthenticationException.class)
    ProblemDetail handleAuthentication(AuthenticationException e) {
        return problem(HttpStatus.UNAUTHORIZED, "Ошибка аутентификации", e.getMessage());
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
                                                                  HttpHeaders headers,
                                                                  HttpStatusCode status,
                                                                  WebRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(error -> errors.putIfAbsent(error.getField(), error.getDefaultMessage()));
        ProblemDetail body = problem(HttpStatus.BAD_REQUEST, "Ошибка валидации", "Запрос содержит некорректные поля");
        body.setProperty("errors", errors);
        return handleExceptionInternal(ex, body, headers, status, request);
    }

    /**
     * Ошибки встроенной method validation Spring MVC — ограничения прямо на параметрах контроллера
     * (например, {@code @Pattern} на {@code @PathVariable}). Если у метода есть такие ограничения,
     * ошибки {@code @Valid @RequestBody} тоже приходят сюда — их раскладываем по полям тела.
     */
    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(HandlerMethodValidationException ex,
                                                                           HttpHeaders headers,
                                                                           HttpStatusCode status,
                                                                           WebRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (ParameterValidationResult result : ex.getParameterValidationResults()) {
            if (result instanceof ParameterErrors parameterErrors) {
                parameterErrors.getFieldErrors()
                        .forEach(error -> errors.putIfAbsent(error.getField(), error.getDefaultMessage()));
            } else {
                String parameter = result.getMethodParameter().getParameterName();
                result.getResolvableErrors()
                        .forEach(error -> errors.putIfAbsent(parameter, error.getDefaultMessage()));
            }
        }
        ProblemDetail body = problem(HttpStatus.BAD_REQUEST, "Ошибка валидации", "Запрос содержит некорректные параметры");
        body.setProperty("errors", errors);
        return handleExceptionInternal(ex, body, headers, HttpStatus.BAD_REQUEST, request);
    }

    private static ProblemDetail problem(HttpStatus status, String title, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(title);
        return problem;
    }
}
