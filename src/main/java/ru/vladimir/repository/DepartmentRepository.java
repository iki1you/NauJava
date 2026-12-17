package ru.vladimir.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import ru.vladimir.model.Department;

/** Доступ к отделами в базе данных через Spring Data. */
@RepositoryRestResource(exported = false)
public interface DepartmentRepository extends CrudRepository<Department, Long> {
}
