package ru.vladimir.controller;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ru.vladimir.dto.TaskForm;
import ru.vladimir.model.Project;
import ru.vladimir.model.Task;
import ru.vladimir.model.TaskPriority;
import ru.vladimir.model.TaskStatus;
import ru.vladimir.model.User;
import ru.vladimir.service.CurrentUserService;
import ru.vladimir.service.ProjectAccessService;
import ru.vladimir.service.ProjectService;
import ru.vladimir.service.TaskService;

/** Карточки задач, формы редактирования и добавление комментариев. */
@Controller
@RequestMapping("/ui/projects/{projectId}/tasks")
public class TaskPageController {
    private final TaskService taskService;
    private final ProjectService projectService;
    private final ProjectAccessService projectAccessService;
    private final CurrentUserService currentUserService;

    /** Получает зависимости, которые Spring передаёт при создании объекта. */
    public TaskPageController(TaskService taskService, ProjectService projectService,
            ProjectAccessService projectAccessService, CurrentUserService currentUserService) {
        this.taskService = taskService;
        this.projectService = projectService;
        this.projectAccessService = projectAccessService;
        this.currentUserService = currentUserService;
    }

    /** Открывает форму новой задачи в незакрытом проекте. */
    @GetMapping("/new")
    public String newTask(@PathVariable Long projectId, Model model) {
        projectAccessService.requireOpen(projectService.findById(projectId));
        model.addAttribute("taskForm", new TaskForm());
        return formPage(projectId, model);
    }

    /** Создаёт задачу или возвращает форму с проверенными полями и ошибками. */
    @PostMapping
    public String create(@PathVariable Long projectId, @ModelAttribute("taskForm") TaskForm form,
            BindingResult errors, Model model) {
        projectAccessService.requireManager(projectService.findById(projectId));
        if (!errors.hasErrors()) {
            try {
                Task task = taskService.create(projectId, form);
                return "redirect:/ui/projects/" + projectId + "/tasks/" + task.getId();
            } catch (IllegalArgumentException exception) {
                errors.reject("task", exception.getMessage());
            }
        }
        return formPage(projectId, model);
    }

    /** Открывает задачу, комментарии и доступные пользователю действия. */
    @GetMapping("/{taskId}")
    public String details(@PathVariable Long projectId, @PathVariable Long taskId, Model model) {
        Task task = taskService.findById(projectId, taskId);
        User user = currentUserService.getCurrentUser();
        boolean canManage = projectAccessService.canManage(task.getProject());
        boolean isAssignee = task.getAssignee() != null && task.getAssignee().getId().equals(user.getId());
        model.addAttribute("task", task);
        model.addAttribute("canManage", canManage);
        model.addAttribute("canChangeStatus", !task.getProject().isClosed()
                && (canManage || (isAssignee && !task.isFinished())));
        if (canManage) {
            model.addAttribute("statuses", TaskStatus.values());
        } else {
            model.addAttribute("statuses", new TaskStatus[] { TaskStatus.IN_PROGRESS, TaskStatus.COMPLETED });
        }
        model.addAttribute("comments", taskService.findComments(projectId, taskId));
        return "task";
    }

    /** Заполняет форму редактирования задачи данными из базы. */
    @GetMapping("/{taskId}/edit")
    public String edit(@PathVariable Long projectId, @PathVariable Long taskId, Model model) {
        Task task = taskService.findById(projectId, taskId);
        projectAccessService.requireOpen(task.getProject());
        model.addAttribute("taskForm", new TaskForm(task));
        model.addAttribute("taskId", taskId);
        return formPage(projectId, model);
    }

    /** Сохраняет задачу; при устаревшей версии оставляет ввод и возвращает HTTP 409. */
    @PostMapping("/{taskId}/edit")
    public String update(@PathVariable Long projectId, @PathVariable Long taskId,
            @ModelAttribute("taskForm") TaskForm form, BindingResult errors, Model model, HttpServletResponse response) {
        projectAccessService.requireManager(projectService.findById(projectId));
        if (!errors.hasErrors()) {
            try {
                taskService.update(projectId, taskId, form);
                return "redirect:/ui/projects/" + projectId + "/tasks/" + taskId;
            } catch (ObjectOptimisticLockingFailureException exception) {
                errors.reject("conflict", "Задача уже изменена. Обновите данные перед сохранением.");
                model.addAttribute("conflict", true);
                response.setStatus(409);
            } catch (IllegalArgumentException exception) {
                errors.reject("task", exception.getMessage());
            }
        }
        model.addAttribute("taskId", taskId);
        return formPage(projectId, model);
    }

    /** Меняет статус через сервис, который проверяет права пользователя. */
    @PostMapping("/{taskId}/status")
    public String changeStatus(@PathVariable Long projectId, @PathVariable Long taskId,
            @RequestParam TaskStatus status) {
        taskService.changeStatus(projectId, taskId, status);
        return "redirect:/ui/projects/" + projectId + "/tasks/" + taskId;
    }

    /** Сохраняет комментарий или оставляет введённый текст с ошибкой. */
    @PostMapping("/{taskId}/comments")
    public String addComment(@PathVariable Long projectId, @PathVariable Long taskId,
            @RequestParam(defaultValue = "") String text, Model model) {
        try {
            taskService.addComment(projectId, taskId, text);
            return "redirect:/ui/projects/" + projectId + "/tasks/" + taskId;
        } catch (IllegalArgumentException exception) {
            model.addAttribute("commentError", exception.getMessage());
            model.addAttribute("commentText", text);
            return details(projectId, taskId, model);
        }
    }

    /** Добавляет проект, участников и перечисления для формы задачи. */
    private String formPage(Long projectId, Model model) {
        Project project = projectService.findById(projectId);
        projectAccessService.requireManager(project);
        model.addAttribute("project", project);
        model.addAttribute("members", projectService.findMembers(projectId));
        model.addAttribute("priorities", TaskPriority.values());
        model.addAttribute("statuses", TaskStatus.values());
        return "task-form";
    }
}
