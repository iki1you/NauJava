package ru.vladimir.dto;

import java.util.List;

/** Результат сбора данных и время выполнения частей отчёта. */
public record ReportSnapshot(long usersCount, List<ProjectSnapshot> projects,
        long usersCountTimeMs, long projectsFetchTimeMs, long totalTimeMs) {
}
