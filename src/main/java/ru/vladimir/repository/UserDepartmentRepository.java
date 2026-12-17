package ru.vladimir.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import ru.vladimir.model.UserDepartment;

/** Доступ к участием в отделах в базе данных через Spring Data. */
@RepositoryRestResource(exported = false)
public interface UserDepartmentRepository extends CrudRepository<UserDepartment, Long> {
}
