package ru.vladimir.model;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import org.hibernate.annotations.ColumnDefault;

/** Комментарий к задаче с автором и временем добавления. */
@Entity
@Table(name = "comments")
public class Comment implements HasId {
    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne
    @JoinColumn(name = "task_id", nullable = false)
    private Task task;

    @ManyToOne
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    @Column(nullable = false, columnDefinition = "text")
    private String text;

    @Column(name = "created_at", nullable = false)
    @ColumnDefault("now()")
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at")
    private Instant updatedAt;

    /** Возвращает идентификатор записи. */
    @Override
    public Long getId() {
        return id;
    }

    /** Устанавливает идентификатор записи. */
    public void setId(Long id) {
        this.id = id;
    }

    /** Возвращает задачу. */
    public Task getTask() {
        return task;
    }

    /** Устанавливает задачу. */
    public void setTask(Task task) {
        this.task = task;
    }

    /** Возвращает автора комментария. */
    public User getAuthor() {
        return author;
    }

    /** Устанавливает автора комментария. */
    public void setAuthor(User author) {
        this.author = author;
    }

    /** Возвращает текст комментария. */
    public String getText() {
        return text;
    }

    /** Устанавливает текст комментария. */
    public void setText(String text) {
        this.text = text;
    }

    /** Возвращает время создания. */
    public Instant getCreatedAt() {
        return createdAt;
    }

    /** Устанавливает время создания. */
    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    /** Возвращает время изменения комментария. */
    public Instant getUpdatedAt() {
        return updatedAt;
    }

    /** Устанавливает время изменения комментария. */
    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
