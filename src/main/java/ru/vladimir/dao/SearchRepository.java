package ru.vladimir.dao;

import java.util.List;

import ru.vladimir.model.Project;
import ru.vladimir.model.ProjectStatus;
import ru.vladimir.model.Task;

/** Запросы поиска из практической работы с Criteria API. */
public interface SearchRepository {
    /** Находит неудалённые проекты указанного статуса. */
    List<Project> findAllByStatusAndDeletedAtIsNull(ProjectStatus status);

    /** Находит задачи проектов с указанным названием без удалённых проектов. */
    List<Task> findByProjectName(String projectName);
}
