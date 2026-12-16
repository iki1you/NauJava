package ru.vladimir.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Сохранённое состояние фонового отчёта и его содержимое в JSON. */
@Entity
@Table(name = "reports")
public class Report implements HasId {
    @Id
    @GeneratedValue
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ReportStatus status = ReportStatus.CREATED;

    @Column(columnDefinition = "text")
    private String content;

    /** Возвращает идентификатор записи. */
    @Override
    public Long getId() {
        return id;
    }

    /** Устанавливает идентификатор записи. */
    public void setId(Long id) {
        this.id = id;
    }

    /** Возвращает состояние. */
    public ReportStatus getStatus() {
        return status;
    }

    /** Устанавливает состояние. */
    public void setStatus(ReportStatus status) {
        this.status = status;
    }

    /** Возвращает содержимое отчёта в JSON. */
    public String getContent() {
        return content;
    }

    /** Устанавливает содержимое отчёта в JSON. */
    public void setContent(String content) {
        this.content = content;
    }
}
