package ru.vladimir.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import ru.vladimir.model.Task;

/** Доступ к задачами в базе данных через Spring Data. */
@RepositoryRestResource(exported = false)
public interface TaskRepository extends CrudRepository<Task, Long> {
    /** Находит задачи проектов с указанным названием без удалённых проектов. */
    @Query("SELECT task FROM Task task WHERE task.project.name = :projectName AND task.project.deletedAt IS NULL")
    List<Task> findByProjectName(@Param("projectName") String projectName);

    /** Возвращает задачи указанного проекта по ID. */
    List<Task> findAllByProjectIdOrderById(Long projectId);

    /** Возвращает задачи исполнителя в указанном проекте. */
    List<Task> findAllByProjectIdAndAssigneeId(Long projectId, Long assigneeId);

    /** Находит задачу и проверяет её принадлежность проекту. */
    Optional<Task> findByIdAndProjectId(Long id, Long projectId);

    /** Возвращает задачи исполнителя из неудалённых проектов с сортировкой по сроку и ID. */
    List<Task> findAllByAssigneeIdAndProjectDeletedAtIsNullOrderByDueDateAscIdAsc(Long assigneeId);
}
