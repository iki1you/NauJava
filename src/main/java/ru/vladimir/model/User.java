package ru.vladimir.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.ColumnDefault;

/** Учётная запись; хранит хеш пароля и общую роль пользователя. */
@Entity
@Table(name = "users")
public class User implements HasId {
    @Id
    @GeneratedValue
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String login;

    @Column(name = "password_hash", nullable = false)
    @JsonIgnore
    private String passwordHash;

    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @ColumnDefault("'USER'")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Role role = Role.USER;

    /** Возвращает идентификатор записи. */
    @Override
    public Long getId() {
        return id;
    }

    /** Устанавливает идентификатор записи. */
    public void setId(Long id) {
        this.id = id;
    }

    /** Возвращает логин. */
    public String getLogin() {
        return login;
    }

    /** Устанавливает логин. */
    public void setLogin(String login) {
        this.login = login;
    }

    /** Возвращает хеш пароля. */
    public String getPasswordHash() {
        return passwordHash;
    }

    /** Устанавливает хеш пароля. */
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    /** Возвращает имя пользователя. */
    public String getFirstName() {
        return firstName;
    }

    /** Устанавливает имя пользователя. */
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    /** Возвращает фамилию пользователя. */
    public String getLastName() {
        return lastName;
    }

    /** Устанавливает фамилию пользователя. */
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    /** Возвращает роль. */
    public Role getRole() {
        return role;
    }

    /** Устанавливает роль. */
    public void setRole(Role role) {
        this.role = role;
    }
}
