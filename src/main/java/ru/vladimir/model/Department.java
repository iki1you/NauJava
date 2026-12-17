package ru.vladimir.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Отдел из ранних практических работ; в основном интерфейсе не используется. */
@Entity
@Table(name = "departments")
public class Department implements HasId {
    @Id
    @GeneratedValue
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true, length = 30)
    private String code;

    @Column(columnDefinition = "text")
    private String description;

    /** Возвращает идентификатор записи. */
    @Override
    public Long getId() {
        return id;
    }

    /** Устанавливает идентификатор записи. */
    public void setId(Long id) {
        this.id = id;
    }

    /** Возвращает название. */
    public String getName() {
        return name;
    }

    /** Устанавливает название. */
    public void setName(String name) {
        this.name = name;
    }

    /** Возвращает код отдела. */
    public String getCode() {
        return code;
    }

    /** Устанавливает код отдела. */
    public void setCode(String code) {
        this.code = code;
    }

    /** Возвращает описание. */
    public String getDescription() {
        return description;
    }

    /** Устанавливает описание. */
    public void setDescription(String description) {
        this.description = description;
    }
}
