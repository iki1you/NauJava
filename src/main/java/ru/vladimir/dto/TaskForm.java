package ru.vladimir.dto;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import ru.vladimir.model.Task;
import ru.vladimir.model.TaskPriority;
import ru.vladimir.model.TaskStatus;

/** Поля задачи, которые руководитель заполняет в браузере. */
public class TaskForm {
    private String title;
    private Long version;
    private String description;
    private Long assigneeId;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dueDate;
    private TaskPriority priority = TaskPriority.MEDIUM;
    private TaskStatus status = TaskStatus.NEW;

    /** Создаёт пустую форму для ввода. */
    public TaskForm() {
    }

    /** Заполняет форму данными существующей записи. */
    public TaskForm(Task task) {
        title = task.getTitle();
        version = task.getVersion();
        description = task.getDescription();
        if (task.getAssignee() != null) {
            assigneeId = task.getAssignee().getId();
        }
        dueDate = task.getDueDate();
        priority = task.getPriority();
        status = task.getStatus();
    }

    /** Возвращает название задачи. */
    public String getTitle() {
        return title;
    }

    /** Возвращает версию записи для проверки одновременных изменений. */
    public Long getVersion() {
        return version;
    }

    /** Устанавливает версию записи для проверки одновременных изменений. */
    public void setVersion(Long version) {
        this.version = version;
    }

    /** Устанавливает название задачи. */
    public void setTitle(String title) {
        this.title = title;
    }

    /** Возвращает описание. */
    public String getDescription() {
        return description;
    }

    /** Устанавливает описание. */
    public void setDescription(String description) {
        this.description = description;
    }

    /** Возвращает идентификатор исполнителя. */
    public Long getAssigneeId() {
        return assigneeId;
    }

    /** Устанавливает идентификатор исполнителя. */
    public void setAssigneeId(Long assigneeId) {
        this.assigneeId = assigneeId;
    }

    /** Возвращает срок выполнения задачи. */
    public LocalDate getDueDate() {
        return dueDate;
    }

    /** Устанавливает срок выполнения задачи. */
    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    /** Возвращает приоритет задачи. */
    public TaskPriority getPriority() {
        return priority;
    }

    /** Устанавливает приоритет задачи. */
    public void setPriority(TaskPriority priority) {
        this.priority = priority;
    }

    /** Возвращает состояние. */
    public TaskStatus getStatus() {
        return status;
    }

    /** Устанавливает состояние. */
    public void setStatus(TaskStatus status) {
        this.status = status;
    }
}
