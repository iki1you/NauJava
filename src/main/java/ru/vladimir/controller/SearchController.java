package ru.vladimir.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.vladimir.model.Project;
import ru.vladimir.model.ProjectStatus;
import ru.vladimir.model.Task;
import ru.vladimir.service.ProjectService;
import ru.vladimir.service.TaskService;

/** Поиск проектов и задач с учётом прав текущего пользователя. */
@RestController
@RequestMapping("/api/search")
public class SearchController {
    private final ProjectService projectService;
    private final TaskService taskService;

    /** Получает зависимости, которые Spring передаёт при создании объекта. */
    public SearchController(ProjectService projectService, TaskService taskService) {
        this.projectService = projectService;
        this.taskService = taskService;
    }

    /** Возвращает проекты выбранного статуса, доступные текущему пользователю. */
    @GetMapping("/projects")
    public List<Project> findProjectsByStatus(@RequestParam("status") ProjectStatus status) {
        return projectService.findAllByStatus(status);
    }

    /** Возвращает задачи доступных проектов с указанным названием. */
    @GetMapping("/tasks")
    public List<Task> findTasksByProjectName(@RequestParam("projectName") String projectName) {
        return taskService.findByProjectName(projectName);
    }
}
