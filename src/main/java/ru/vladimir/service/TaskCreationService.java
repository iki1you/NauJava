package ru.vladimir.service;

import ru.vladimir.model.Task;

/** Учебный пример создания задачи и первого комментария в одной транзакции. */
public interface TaskCreationService {
    /** Сохраняет задачу и первый комментарий в одной транзакции. */
    Task createTaskWithComment(Long projectId, String title, Long authorId, String commentText);
}
