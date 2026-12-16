package ru.vladimir.model;

/** Этап жизненного цикла проекта и его название в интерфейсе. */
public enum ProjectStatus {
    /** Новый проект. */
    NEW("Новый"),
    /** Проект в работе. */
    IN_PROGRESS("В работе"),
    /** Завершённый проект. */
    COMPLETED("Завершён"),
    /** Отменённый проект. */
    CANCELLED("Отменён");

    private final String displayName;

    /** Сохраняет русское название значения для интерфейса. */
    ProjectStatus(String displayName) {
        this.displayName = displayName;
    }

    /** Возвращает русское название для интерфейса. */
    public String getDisplayName() {
        return displayName;
    }
}
