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

/** Участие пользователя в отделе из ранних практических работ. */
@Entity
@Table(name = "user_departments", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "department_id"}))
public class UserDepartment implements HasId {
    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;

    @Column(nullable = false, length = 100)
    private String position;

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

    /** Возвращает учётную запись. */
    public User getUser() {
        return user;
    }

    /** Устанавливает учётную запись. */
    public void setUser(User user) {
        this.user = user;
    }

    /** Возвращает отдел. */
    public Department getDepartment() {
        return department;
    }

    /** Устанавливает отдел. */
    public void setDepartment(Department department) {
        this.department = department;
    }

    /** Возвращает должность в отделе. */
    public String getPosition() {
        return position;
    }

    /** Устанавливает должность в отделе. */
    public void setPosition(String position) {
        this.position = position;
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
