package ru.vladimir.model;

/** Состояние задачи и его название в интерфейсе. */
public enum TaskStatus {
    /** Новая задача. */
    NEW("Новая"),
    /** Задача в работе. */
    IN_PROGRESS("В работе"),
    /** Завершённая задача. */
    COMPLETED("Завершена"),
    /** Отменённая задача. */
    CANCELLED("Отменена");

    private final String displayName;

    /** Сохраняет русское название значения для интерфейса. */
    TaskStatus(String displayName) {
        this.displayName = displayName;
    }

    /** Возвращает русское название для интерфейса. */
    public String getDisplayName() {
        return displayName;
    }
}
