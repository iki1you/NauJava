package ru.vladimir.model;

import java.time.Instant;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import org.hibernate.annotations.ColumnDefault;

/** Задача проекта с исполнителем, сроком, приоритетом и статусом. */
@Entity
@Table(name = "tasks")
public class Task implements HasId {
    @Id
    @GeneratedValue
    private Long id;

    @Version
    @Column(nullable = false)
    @ColumnDefault("0")
    private long version;

    @ManyToOne
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @ManyToOne
    @JoinColumn(name = "assignee_id")
    private User assignee;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "text")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @ColumnDefault("'NEW'")
    private TaskStatus status = TaskStatus.NEW;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @ColumnDefault("'MEDIUM'")
    private TaskPriority priority = TaskPriority.MEDIUM;

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Column(name = "created_at", nullable = false)
    @ColumnDefault("now()")
    private Instant createdAt = Instant.now();

    /** Возвращает идентификатор записи. */
    @Override
    public Long getId() {
        return id;
    }

    /** Устанавливает идентификатор записи. */
    public void setId(Long id) {
        this.id = id;
    }

    /** Возвращает версию записи для проверки одновременных изменений. */
    public long getVersion() {
        return version;
    }

    /** Проверяет, завершена ли задача или отменена. */
    public boolean isFinished() {
        return status == TaskStatus.COMPLETED || status == TaskStatus.CANCELLED;
    }

    /** Проверяет, прошёл ли срок незавершённой задачи относительно текущей даты. */
    public boolean isOverdue() {
        return dueDate != null && dueDate.isBefore(LocalDate.now()) && !isFinished();
    }

    /** Возвращает проект. */
    public Project getProject() {
        return project;
    }

    /** Устанавливает проект. */
    public void setProject(Project project) {
        this.project = project;
    }

    /** Возвращает исполнителя задачи. */
    public User getAssignee() {
        return assignee;
    }

    /** Устанавливает исполнителя задачи. */
    public void setAssignee(User assignee) {
        this.assignee = assignee;
    }

    /** Возвращает название задачи. */
    public String getTitle() {
        return title;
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

    /** Возвращает состояние. */
    public TaskStatus getStatus() {
        return status;
    }

    /** Устанавливает состояние. */
    public void setStatus(TaskStatus status) {
        this.status = status;
    }

    /** Возвращает приоритет задачи. */
    public TaskPriority getPriority() {
        return priority;
    }

    /** Устанавливает приоритет задачи. */
    public void setPriority(TaskPriority priority) {
        this.priority = priority;
    }

    /** Возвращает срок выполнения задачи. */
    public LocalDate getDueDate() {
        return dueDate;
    }

    /** Устанавливает срок выполнения задачи. */
    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    /** Возвращает время создания. */
    public Instant getCreatedAt() {
        return createdAt;
    }

    /** Устанавливает время создания. */
    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
