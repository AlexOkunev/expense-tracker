package com.expensetracker.user;

import com.expensetracker.user.api.EmailAlreadyUsedException;
import com.expensetracker.user.api.UserNotFoundException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.Optional;

/**
 * Внутренняя логика модуля пользователей. Другие модули обращаются к ней только через команды/запросы из {@code user.api}.
 */
@Service
class UserService {

    private final UserRepository repository;

    UserService(UserRepository repository) {
        this.repository = repository;
    }

    User register(String name, String email, String passwordHash) {
        String normalizedEmail = normalizeEmail(email);
        if (repository.existsByEmail(normalizedEmail)) {
            throw new EmailAlreadyUsedException(normalizedEmail);
        }
        try {
            return repository.save(new User(name.strip(), normalizedEmail, passwordHash));
        } catch (DuplicateKeyException e) {
            // параллельная регистрация с тем же email — сработал уникальный индекс
            throw new EmailAlreadyUsedException(normalizedEmail);
        }
    }

    Optional<User> findByEmail(String email) {
        return repository.findByEmail(normalizeEmail(email));
    }

    User getById(String id) {
        return repository.findById(id).orElseThrow(() -> new UserNotFoundException(id));
    }

    static String normalizeEmail(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }
}
