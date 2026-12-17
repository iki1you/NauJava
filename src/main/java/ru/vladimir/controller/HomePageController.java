package ru.vladimir.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ru.vladimir.model.TaskStatus;
import ru.vladimir.service.TaskService;

/** Главная страница и личный список назначенных задач. */
@Controller
public class HomePageController {
    private final TaskService taskService;

    /** Получает зависимости, которые Spring передаёт при создании объекта. */
    public HomePageController(TaskService taskService) {
        this.taskService = taskService;
    }

    /** Перенаправляет главную страницу на список проектов. */
    @GetMapping("/")
    public String home() {
        return "redirect:/ui/projects";
    }

    /** Показывает назначенные задачи с фильтрами по статусу и просрочке. */
    @GetMapping("/ui/tasks")
    public String myTasks(@RequestParam(required = false) TaskStatus status,
            @RequestParam(defaultValue = "false") boolean overdue, Model model) {
        model.addAttribute("tasks", taskService.findMyTasks(status, overdue));
        model.addAttribute("statuses", TaskStatus.values());
        model.addAttribute("selectedStatus", status);
        model.addAttribute("overdue", overdue);
        return "my-tasks";
    }
}
