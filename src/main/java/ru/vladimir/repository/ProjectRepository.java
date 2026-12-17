package ru.vladimir.repository;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import ru.vladimir.model.MembershipStatus;
import ru.vladimir.model.Project;
import ru.vladimir.model.ProjectStatus;

/** Доступ к проектами в базе данных через Spring Data. */
@RepositoryRestResource(exported = false)
public interface ProjectRepository extends CrudRepository<Project, Long> {
    /** Находит проект по ID, если дата удаления не заполнена. */
    Optional<Project> findByIdAndDeletedAtIsNull(Long id);

    /** Возвращает все неудалённые проекты. */
    List<Project> findAllByDeletedAtIsNull();

    /** Находит неудалённые проекты указанного статуса. */
    List<Project> findAllByStatusAndDeletedAtIsNull(ProjectStatus status);

    /** Выбирает доступные проекты в порядке ID, при необходимости фильтрует по статусу. */
    @Query("""
            SELECT project FROM Project project
            WHERE project.deletedAt IS NULL
              AND (:status IS NULL OR project.status = :status)
              AND (:admin = true OR EXISTS (
                  SELECT membership.id FROM ProjectMember membership
                  WHERE membership.project = project AND membership.user.id = :userId
                    AND membership.status = :membershipStatus
              ))
            ORDER BY project.id
            """)
    Page<Project> findVisibleProjects(@Param("userId") Long userId, @Param("admin") boolean admin,
            @Param("membershipStatus") MembershipStatus membershipStatus, @Param("status") ProjectStatus status,
            Pageable pageable);

    // Изменения состава и задач одного проекта выполняются по очереди.
    /** Блокирует неудалённый проект до конца транзакции изменения. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT project FROM Project project WHERE project.id = :id AND project.deletedAt IS NULL")
    Optional<Project> findActiveForUpdate(@Param("id") Long id);
}
