package ru.vladimir.controller;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import ru.vladimir.dto.ReportSnapshot;
import ru.vladimir.dto.UserForm;
import ru.vladimir.dto.UserRequest;
import ru.vladimir.model.Report;
import ru.vladimir.model.ReportStatus;
import ru.vladimir.service.ReportService;
import ru.vladimir.service.UserService;
import tools.jackson.databind.json.JsonMapper;

/** Простые страницы управления пользователями и просмотра отчётов. */
@Controller
@RequestMapping("/admin")
public class AdminPageController {
    private final UserService userService;
    private final ReportService reportService;
    private final JsonMapper jsonMapper;

    /** Получает зависимости, которые Spring передаёт при создании объекта. */
    public AdminPageController(UserService userService, ReportService reportService, JsonMapper jsonMapper) {
        this.userService = userService;
        this.reportService = reportService;
        this.jsonMapper = jsonMapper;
    }

    /** Открывает таблицу учётных записей. */
    @GetMapping("/users")
    public String users(Model model) {
        model.addAttribute("users", userService.findAll());
        return "admin-users";
    }

    /** Открывает пустую форму пользователя. */
    @GetMapping("/users/new")
    public String newUser(Model model) {
        model.addAttribute("userForm", new UserForm());
        return "admin-user-form";
    }

    /** Сохраняет нового пользователя или возвращает форму с сообщением об ошибке. */
    @PostMapping("/users")
    public String createUser(@ModelAttribute("userForm") UserForm form, Model model) {
        try {
            userService.addUser(new UserRequest(form.getLogin(), form.getFirstName(), form.getLastName(), form.getPassword()));
            return "redirect:/admin/users";
        } catch (IllegalArgumentException exception) {
            model.addAttribute("message", exception.getMessage());
        } catch (DataIntegrityViolationException exception) {
            model.addAttribute("message", "Пользователь с таким логином уже существует.");
        }
        form.setPassword(null);
        return "admin-user-form";
    }

    /** Заполняет форму текущими данными пользователя без пароля. */
    @GetMapping("/users/{id}/edit")
    public String editUser(@PathVariable Long id, Model model) {
        model.addAttribute("userId", id);
        model.addAttribute("userForm", new UserForm(userService.findById(id)));
        return "admin-user-form";
    }

    /** Обновляет данные пользователя и сохраняет прежний пароль при пустом поле. */
    @PostMapping("/users/{id}/edit")
    public String updateUser(@PathVariable Long id, @ModelAttribute("userForm") UserForm form, Model model) {
        String password = form.getPassword();
        if (password != null && password.isEmpty()) {
            password = null;
        }
        try {
            userService.updateUser(id, new UserRequest(form.getLogin(), form.getFirstName(), form.getLastName(), password), true);
            return "redirect:/admin/users";
        } catch (IllegalArgumentException exception) {
            model.addAttribute("message", exception.getMessage());
        } catch (DataIntegrityViolationException exception) {
            model.addAttribute("message", "Пользователь с таким логином уже существует.");
        }
        form.setPassword(null);
        model.addAttribute("userId", id);
        return "admin-user-form";
    }

    /** Открывает список ранее созданных отчётов. */
    @GetMapping("/reports")
    public String reports(Model model) {
        model.addAttribute("reports", reportService.findAll());
        return "admin-reports";
    }

    /** Ставит новый отчёт в очередь и открывает страницу состояния. */
    @PostMapping("/reports")
    public String createReport() {
        Long id = reportService.createReport();
        reportService.generateReportAsync(id);
        return "redirect:/admin/reports/" + id;
    }

    /** Показывает состояние отчёта или его готовый результат. */
    @GetMapping("/reports/{id}")
    public String report(@PathVariable Long id, Model model) {
        Report report = reportService.findById(id);
        if (report.getStatus() == ReportStatus.COMPLETED) {
            model.addAttribute("snapshot", jsonMapper.readValue(report.getContent(), ReportSnapshot.class));
            return "report";
        }
        model.addAttribute("report", report);
        return "report-status";
    }
}
