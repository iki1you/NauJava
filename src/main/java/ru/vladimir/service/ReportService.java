package ru.vladimir.service;

import java.util.List;
import ru.vladimir.model.Report;

/** Создание, чтение и фоновое формирование отчётов. */
public interface ReportService {
    /** Возвращает отчёты, начиная с последнего созданного. */
    List<Report> findAll();
    /** Создаёт запись отчёта в состоянии ожидания и возвращает ID. */
    Long createReport();

    /** Находит отчёт по ID или сообщает об отсутствии. */
    Report findById(Long id);

    /** Ставит отчёт в очередь одного фонового исполнителя. */
    void generateReportAsync(Long id);
}
