package ru.vladimir.repository;

import java.util.Optional;
import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import ru.vladimir.model.Role;
import ru.vladimir.model.User;

/** Доступ к учётными записями в базе данных через Spring Data. */
@RepositoryRestResource
public interface UserRepository extends CrudRepository<User, Long> {
    /** Находит учётную запись по уникальному логину. */
    Optional<User> findByLogin(String login);

    /** Проверяет, есть ли пользователь с указанной ролью. */
    boolean existsByRole(Role role);

    /** Возвращает учётные записи по возрастанию ID. */
    List<User> findAllByOrderById();
}
