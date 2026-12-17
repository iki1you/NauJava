package ru.vladimir.model;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import org.hibernate.annotations.ColumnDefault;

/** Проект команды; дата удаления скрывает его из рабочих списков. */
@Entity
@Table(name = "projects")
public class Project implements HasId, SoftDeletable {
    @Id
    @GeneratedValue
    private Long id;

    @Version
    @Column(nullable = false)
    @ColumnDefault("0")
    private long version;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "text")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @ColumnDefault("'NEW'")
    private ProjectStatus status = ProjectStatus.NEW;

    @Column(name = "created_at", nullable = false)
    @ColumnDefault("now()")
    private Instant createdAt = Instant.now();

    @Column(name = "deleted_at")
    private Instant deletedAt;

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

    /** Проверяет, завершён ли проект или отменён. */
    public boolean isClosed() {
        return status == ProjectStatus.COMPLETED || status == ProjectStatus.CANCELLED;
    }

    /** Возвращает название. */
    public String getName() {
        return name;
    }

    /** Устанавливает название. */
    public void setName(String name) {
        this.name = name;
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
    public ProjectStatus getStatus() {
        return status;
    }

    /** Устанавливает состояние. */
    public void setStatus(ProjectStatus status) {
        this.status = status;
    }

    /** Возвращает время создания. */
    public Instant getCreatedAt() {
        return createdAt;
    }

    /** Устанавливает время создания. */
    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    /** Возвращает время мягкого удаления. */
    @Override
    public Instant getDeletedAt() {
        return deletedAt;
    }

    /** Устанавливает время мягкого удаления. */
    @Override
    public void setDeletedAt(Instant deletedAt) {
        this.deletedAt = deletedAt;
    }
}
