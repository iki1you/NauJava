package ru.vladimir.service;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ru.vladimir.model.Project;
import ru.vladimir.model.ProjectMember;
import ru.vladimir.model.ProjectStatus;

/** Операции с проектами и участниками с проверкой доступа. */
public interface ProjectService {
    /** Создаёт проект и активное членство его руководителя в одной транзакции. */
    Project createProject(String name, String description);

    /** Возвращает неудалённый проект после проверки доступа. */
    Project findById(Long id);

    /** Возвращает неудалённые проекты, доступные текущему пользователю. */
    List<Project> findAll();

    /** Отбирает доступные текущему пользователю проекты по статусу. */
    List<Project> findAllByStatus(ProjectStatus status);

    /** Возвращает страницу доступных проектов. При пустом статусе показывает все статусы. */
    Page<Project> findPage(ProjectStatus status, Pageable pageable);

    /** Проверяет права и версию формы, затем сохраняет название, описание и статус проекта. */
    void updateProject(Long id, String name, String description, ProjectStatus status, Long version);

    /** Помечает проект удалённым после проверки прав руководителя. */
    void deleteById(Long id);

    /** Возвращает активных участников доступного проекта. */
    List<ProjectMember> findMembers(Long id);

    /** Добавляет пользователя по логину или восстанавливает его прежнее членство. */
    void addMember(Long id, String login);

    /** Делает членство неактивным и снимает назначения задач в одной транзакции. */
    void removeMember(Long id, Long userId);

    /** Передаёт руководство активному участнику, оставляя прежнего руководителя участником. */
    void transferManagement(Long id, Long userId);
}
