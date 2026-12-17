package ru.vladimir.dto;

import ru.vladimir.model.Project;
import ru.vladimir.model.ProjectStatus;

/** Поля формы создания и редактирования проекта. */
public class ProjectForm {
    private String name;
    private Long version;
    private String description;
    private ProjectStatus status = ProjectStatus.NEW;

    /** Создаёт пустую форму для ввода. */
    public ProjectForm() {
    }

    /** Заполняет форму данными существующей записи. */
    public ProjectForm(Project project) {
        name = project.getName();
        version = project.getVersion();
        description = project.getDescription();
        status = project.getStatus();
    }

    /** Возвращает название. */
    public String getName() {
        return name;
    }

    /** Возвращает версию записи для проверки одновременных изменений. */
    public Long getVersion() {
        return version;
    }

    /** Устанавливает версию записи для проверки одновременных изменений. */
    public void setVersion(Long version) {
        this.version = version;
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
}
