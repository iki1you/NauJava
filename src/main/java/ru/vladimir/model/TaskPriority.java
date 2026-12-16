package ru.vladimir.model;

/** Приоритет задачи и его название в интерфейсе. */
public enum TaskPriority {
    /** Низкий приоритет. */
    LOW("Низкий"),
    /** Средний приоритет по умолчанию. */
    MEDIUM("Средний"),
    /** Высокий приоритет. */
    HIGH("Высокий");

    private final String displayName;

    /** Сохраняет русское название значения для интерфейса. */
    TaskPriority(String displayName) {
        this.displayName = displayName;
    }

    /** Возвращает русское название для интерфейса. */
    public String getDisplayName() {
        return displayName;
    }
}
