package ru.vladimir.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import ru.vladimir.model.Comment;

/** Доступ к комментариями в базе данных через Spring Data. */
@RepositoryRestResource(exported = false)
public interface CommentRepository extends CrudRepository<Comment, Long> {
    /** Возвращает комментарии задачи в порядке добавления. */
    List<Comment> findAllByTaskIdOrderByCreatedAtAscIdAsc(Long taskId);
}
