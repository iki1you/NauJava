package ru.vladimir.repository;

import java.util.List;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import ru.vladimir.model.Report;
import ru.vladimir.model.ReportStatus;

/** Доступ к отчётами в базе данных через Spring Data. */
@RepositoryRestResource(exported = false)
public interface ReportRepository extends CrudRepository<Report, Long> {
    /** Возвращает отчёты с указанным состоянием. */
    List<Report> findAllByStatus(ReportStatus status);

    /** Возвращает отчёты, начиная с последнего созданного. */
    List<Report> findAllByOrderByIdDesc();
}
