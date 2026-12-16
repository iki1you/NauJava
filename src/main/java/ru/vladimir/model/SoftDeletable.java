package ru.vladimir.model;

import java.time.Instant;

/** Признак удаления без физического удаления строки из базы. */
public interface SoftDeletable {
    /** Возвращает время мягкого удаления. */
    Instant getDeletedAt();

    /** Устанавливает время мягкого удаления. */
    void setDeletedAt(Instant deletedAt);
}
