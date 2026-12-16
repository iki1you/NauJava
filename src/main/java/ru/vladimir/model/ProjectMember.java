package ru.vladimir.model;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import org.hibernate.annotations.ColumnDefault;

/** Членство пользователя в проекте с отдельной ролью и состоянием. */
@Entity
@Table(name = "project_members", uniqueConstraints = @UniqueConstraint(columnNames = {"project_id", "user_id"}))
public class ProjectMember implements HasId {
    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @ColumnDefault("'MEMBER'")
    private ProjectRole role = ProjectRole.MEMBER;

    @Column(name = "joined_at", nullable = false)
    @ColumnDefault("now()")
    private Instant joinedAt = Instant.now();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @ColumnDefault("'ACTIVE'")
    private MembershipStatus status = MembershipStatus.ACTIVE;

    /** Возвращает идентификатор записи. */
    @Override
    public Long getId() {
        return id;
    }

    /** Устанавливает идентификатор записи. */
    public void setId(Long id) {
        this.id = id;
    }

    /** Возвращает проект. */
    public Project getProject() {
        return project;
    }

    /** Устанавливает проект. */
    public void setProject(Project project) {
        this.project = project;
    }

    /** Возвращает учётную запись. */
    public User getUser() {
        return user;
    }

    /** Устанавливает учётную запись. */
    public void setUser(User user) {
        this.user = user;
    }

    /** Возвращает роль. */
    public ProjectRole getRole() {
        return role;
    }

    /** Устанавливает роль. */
    public void setRole(ProjectRole role) {
        this.role = role;
    }

    /** Возвращает время добавления участника. */
    public Instant getJoinedAt() {
        return joinedAt;
    }

    /** Устанавливает время добавления участника. */
    public void setJoinedAt(Instant joinedAt) {
        this.joinedAt = joinedAt;
    }

    /** Возвращает состояние. */
    public MembershipStatus getStatus() {
        return status;
    }

    /** Устанавливает состояние. */
    public void setStatus(MembershipStatus status) {
        this.status = status;
    }
}
