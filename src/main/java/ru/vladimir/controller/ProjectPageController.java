package ru.vladimir.controller;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.validation.BindingResult;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ru.vladimir.dto.ProjectForm;
import ru.vladimir.model.Project;
import ru.vladimir.model.ProjectStatus;
import ru.vladimir.service.ProjectAccessService;
import ru.vladimir.service.ProjectService;
import ru.vladimir.service.TaskService;

/** Страницы проектов и формы управления составом команды. */
@Controller
@RequestMapping("/ui/projects")
public class ProjectPageController {
    private static final int PROJECTS_PER_PAGE = 10;

    private final ProjectService projectService;
    private final ProjectAccessService projectAccessService;
    private final TaskService taskService;

    /** Получает зависимости, которые Spring передаёт при создании объекта. */
    public ProjectPageController(ProjectService projectService, ProjectAccessService projectAccessService,
            TaskService taskService) {
        this.projectService = projectService;
        this.projectAccessService = projectAccessService;
        this.taskService = taskService;
    }

    /** Открывает страницу доступных проектов с необязательным фильтром по статусу. */
    @GetMapping
    public String list(@RequestParam(required = false) ProjectStatus status,
            @RequestParam(defaultValue = "1") int page, Model model) {
        int pageNumber = Math.max(1, page);
        if (pageNumber > Integer.MAX_VALUE / PROJECTS_PER_PAGE) {
            throw new IllegalArgumentException("Проверьте номер страницы.");
        }
        Page<Project> projects = projectService.findPage(status, PageRequest.of(pageNumber - 1, PROJECTS_PER_PAGE));
        if (pageNumber > 1 && projects.isEmpty()) {
            int lastPage = Math.max(1, projects.getTotalPages());
            if (status != null) {
                return "redirect:/ui/projects?page=" + lastPage + "&status=" + status.name();
            }
            return "redirect:/ui/projects?page=" + lastPage;
        }
        model.addAttribute("projects", projects.getContent());
        model.addAttribute("projectsPage", projects);
        model.addAttribute("pageNumber", pageNumber);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("statuses", ProjectStatus.values());
        return "projects";
    }

    /** Открывает пустую форму проекта. */
    @GetMapping("/new")
    public String newProject(Model model) {
        model.addAttribute("projectForm", new ProjectForm());
        return "project-form";
    }

    /** Создаёт проект или повторно показывает заполненную форму с ошибками. */
    @PostMapping
    public String create(@ModelAttribute("projectForm") ProjectForm form, BindingResult errors, Model model) {
        if (!errors.hasErrors()) {
            try {
                Project project = projectService.createProject(form.getName(), form.getDescription());
                return "redirect:/ui/projects/" + project.getId();
            } catch (IllegalArgumentException exception) {
                errors.reject("project", exception.getMessage());
            }
        }
        return "project-form";
    }

    /** Загружает проект, активных участников, задачи и права для карточки. */
    @GetMapping("/{id}")
    public String details(@PathVariable Long id, Model model) {
        Project project = projectService.findById(id);
        model.addAttribute("project", project);
        model.addAttribute("canManage", projectAccessService.canManage(project));
        model.addAttribute("members", projectService.findMembers(id));
        model.addAttribute("tasks", taskService.findByProject(id));
        model.addAttribute("statuses", ProjectStatus.values());
        if (!model.containsAttribute("projectForm")) {
            model.addAttribute("projectForm", new ProjectForm(project));
        }
        return "project";
    }

    /** Сохраняет проект; при конфликте возвращает HTTP 409 и оставляет введённые значения. */
    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @ModelAttribute("projectForm") ProjectForm form,
            BindingResult errors, Model model, HttpServletResponse response) {
        projectAccessService.requireManager(projectService.findById(id));
        if (!errors.hasErrors()) {
            try {
                projectService.updateProject(id, form.getName(), form.getDescription(), form.getStatus(), form.getVersion());
                return "redirect:/ui/projects/" + id;
            } catch (ObjectOptimisticLockingFailureException exception) {
                errors.reject("conflict", "Проект уже изменён. Обновите данные перед сохранением.");
                model.addAttribute("conflict", true);
                response.setStatus(409);
            } catch (IllegalArgumentException exception) {
                errors.reject("project", exception.getMessage());
            }
        }
        return details(id, model);
    }

    /** Возвращает закрытый проект в статус «В работе» с проверкой версии. */
    @PostMapping("/{id}/reopen")
    public String reopen(@PathVariable Long id, @RequestParam Long version) {
        Project project = projectService.findById(id);
        projectService.updateProject(id, project.getName(), project.getDescription(), ProjectStatus.IN_PROGRESS, version);
        return "redirect:/ui/projects/" + id;
    }

    /** Показывает подтверждение удаления после проверки прав. */
    @GetMapping("/{id}/delete")
    public String confirmDelete(@PathVariable Long id, Model model) {
        Project project = projectService.findById(id);
        projectAccessService.requireManager(project);
        model.addAttribute("project", project);
        return "project-delete";
    }

    /** Выполняет мягкое удаление и возвращает к списку проектов. */
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        projectService.deleteById(id);
        return "redirect:/ui/projects";
    }

    /** Добавляет участника или показывает ошибку возле формы состава. */
    @PostMapping("/{id}/members")
    public String addMember(@PathVariable Long id, @RequestParam(defaultValue = "") String login, Model model) {
        try {
            projectService.addMember(id, login);
            return "redirect:/ui/projects/" + id;
        } catch (IllegalArgumentException exception) {
            model.addAttribute("memberError", exception.getMessage());
            model.addAttribute("memberLogin", login);
            return details(id, model);
        }
    }

    /** Исключает участника или показывает причину отказа. */
    @PostMapping("/{id}/members/{userId}/remove")
    public String removeMember(@PathVariable Long id, @PathVariable Long userId, Model model) {
        try {
            projectService.removeMember(id, userId);
            return "redirect:/ui/projects/" + id;
        } catch (IllegalArgumentException exception) {
            model.addAttribute("memberError", exception.getMessage());
            return details(id, model);
        }
    }

    /** Передаёт руководство выбранному участнику через сервис. */
    @PostMapping("/{id}/manager")
    public String transferManagement(@PathVariable Long id, @RequestParam Long userId, Model model) {
        try {
            projectService.transferManagement(id, userId);
            return "redirect:/ui/projects/" + id;
        } catch (IllegalArgumentException exception) {
            model.addAttribute("memberError", exception.getMessage());
            return details(id, model);
        }
    }
}
