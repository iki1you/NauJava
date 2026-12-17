package ru.vladimir.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.repository.CrudRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import ru.vladimir.model.ProjectMember;
import ru.vladimir.model.MembershipStatus;
import ru.vladimir.model.ProjectRole;

/** Доступ к членством в проектах в базе данных через Spring Data. */
@RepositoryRestResource(exported = false)
public interface ProjectMemberRepository extends CrudRepository<ProjectMember, Long> {
    /** Находит единственную запись членства пользователя в проекте. */
    Optional<ProjectMember> findByProjectIdAndUserId(Long projectId, Long userId);

    /** Проверяет членство пользователя с указанным состоянием. */
    boolean existsByProjectIdAndUserIdAndStatus(Long projectId, Long userId, MembershipStatus status);

    /** Проверяет членство с указанными состоянием и ролью. */
    boolean existsByProjectIdAndUserIdAndStatusAndRole(
            Long projectId, Long userId, MembershipStatus status, ProjectRole role);

    /** Возвращает участников проекта с указанным состоянием. */
    List<ProjectMember> findAllByProjectIdAndStatusOrderById(Long projectId, MembershipStatus status);
}
