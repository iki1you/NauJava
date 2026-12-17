package ru.vladimir.service;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import ru.vladimir.dto.TaskForm;
import ru.vladimir.model.Comment;
import ru.vladimir.model.MembershipStatus;
import ru.vladimir.model.Project;
import ru.vladimir.model.ProjectMember;
import ru.vladimir.model.Task;
import ru.vladimir.model.TaskStatus;
import ru.vladimir.model.User;
import ru.vladimir.repository.CommentRepository;
import ru.vladimir.repository.ProjectMemberRepository;
import ru.vladimir.repository.TaskRepository;

/** Создание задач, назначение исполнителей и обсуждение задач. */
@Service
@Transactional
public class TaskService {
    private final TaskRepository taskRepository;
    private final CommentRepository commentRepository;
    private final ProjectMemberRepository memberRepository;
    private final ProjectAccessService projectAccessService;
    private final CurrentUserService currentUserService;

    /** Получает зависимости, которые Spring передаёт при создании объекта. */
    public TaskService(TaskRepository taskRepository, CommentRepository commentRepository,
            ProjectMemberRepository memberRepository, ProjectAccessService projectAccessService,
            CurrentUserService currentUserService) {
        this.taskRepository = taskRepository;
        this.commentRepository = commentRepository;
        this.memberRepository = memberRepository;
        this.projectAccessService = projectAccessService;
        this.currentUserService = currentUserService;
    }

    /** Возвращает задачи доступного пользователю проекта. */
    @Transactional(readOnly = true)
    public List<Task> findByProject(Long projectId) {
        projectAccessService.findById(projectId);
        return taskRepository.findAllByProjectIdOrderById(projectId);
    }

    /** Проверяет проект и принадлежность задачи перед открытием карточки. */
    @Transactional(readOnly = true)
    public Task findById(Long projectId, Long taskId) {
        projectAccessService.findById(projectId);
        return findProjectTask(projectId, taskId);
    }

    /** Поиск для REST API возвращает задачи только из доступных проектов. */
    @Transactional(readOnly = true)
    public List<Task> findByProjectName(String projectName) {
        List<Task> result = new ArrayList<>();
        for (Task task : taskRepository.findByProjectName(projectName)) {
            if (projectAccessService.canView(task.getProject())) {
                result.add(task);
            }
        }
        return result;
    }

    /** Создаёт новую задачу от имени руководителя. */
    public Task create(Long projectId, TaskForm form) {
        Project project = projectAccessService.findForUpdate(projectId);
        projectAccessService.requireManager(project);
        projectAccessService.requireOpen(project);
        Task task = new Task();
        task.setProject(project);
        fillTask(task, form);
        task.setStatus(TaskStatus.NEW);
        return taskRepository.save(task);
    }

    /** Сохраняет изменения полей задачи, сделанные руководителем. */
    public void update(Long projectId, Long taskId, TaskForm form) {
        Project project = projectAccessService.findForUpdate(projectId);
        projectAccessService.requireManager(project);
        projectAccessService.requireOpen(project);
        Task task = findProjectTask(projectId, taskId);
        if (form.getVersion() == null || form.getVersion() != task.getVersion()) {
            throw new ObjectOptimisticLockingFailureException(Task.class, taskId);
        }
        fillTask(task, form);
        taskRepository.save(task);
    }

    /** Разрешает исполнителю менять статус своей задачи в пределах его прав. */
    public void changeStatus(Long projectId, Long taskId, TaskStatus status) {
        Project project = projectAccessService.findForUpdate(projectId);
        projectAccessService.requireOpen(project);
        Task task = findProjectTask(projectId, taskId);
        User user = currentUserService.getCurrentUser();
        if (!projectAccessService.canManage(project)) {
            if (task.getAssignee() == null || !task.getAssignee().getId().equals(user.getId())) {
                throw new AccessDeniedException("Менять статус может исполнитель этой задачи.");
            }
            if (status != TaskStatus.IN_PROGRESS && status != TaskStatus.COMPLETED) {
                throw new AccessDeniedException("Исполнитель может начать или завершить задачу.");
            }
            if (task.isFinished()) {
                throw new AccessDeniedException("Повторно открыть завершённую или отменённую задачу может руководитель.");
            }
        }
        if (status == null) {
            throw new IllegalArgumentException("Выберите статус задачи.");
        }
        task.setStatus(status);
        taskRepository.save(task);
    }

    /** Показывает комментарии в порядке добавления. */
    @Transactional(readOnly = true)
    public List<Comment> findComments(Long projectId, Long taskId) {
        findById(projectId, taskId);
        return commentRepository.findAllByTaskIdOrderByCreatedAtAscIdAsc(taskId);
    }

    /** Берёт автора из сессии, затем сохраняет непустой комментарий. */
    public void addComment(Long projectId, Long taskId, String text) {
        Project project = projectAccessService.findForUpdate(projectId);
        projectAccessService.requireOpen(project);
        Task task = findProjectTask(projectId, taskId);
        if (!StringUtils.hasText(text)) {
            throw new IllegalArgumentException("Введите текст комментария.");
        }
        Comment comment = new Comment();
        comment.setTask(task);
        comment.setAuthor(currentUserService.getCurrentUser());
        comment.setText(text);
        commentRepository.save(comment);
    }

    /** Личный список задач с фильтром по статусу и просрочке. */
    @Transactional(readOnly = true)
    public List<Task> findMyTasks(TaskStatus status, boolean overdueOnly) {
        User user = currentUserService.getCurrentUser();
        List<Task> result = new ArrayList<>();
        for (Task task : taskRepository.findAllByAssigneeIdAndProjectDeletedAtIsNullOrderByDueDateAscIdAsc(user.getId())) {
            if (projectAccessService.canView(task.getProject())
                    && (status == null || task.getStatus() == status)
                    && (!overdueOnly || task.isOverdue())) {
                result.add(task);
            }
        }
        return result;
    }

    /** Находит задачу внутри указанного проекта или сообщает об отсутствии. */
    private Task findProjectTask(Long projectId, Long taskId) {
        Optional<Task> task = taskRepository.findByIdAndProjectId(taskId, projectId);
        if (task.isEmpty()) {
            throw new NoSuchElementException("Задача не найдена.");
        }
        return task.get();
    }

    /** Проверяет поля и активное членство исполнителя, затем заполняет задачу. */
    private void fillTask(Task task, TaskForm form) {
        if (!StringUtils.hasText(form.getTitle()) || form.getTitle().length() > 255) {
            throw new IllegalArgumentException("Укажите название задачи длиной до 255 символов.");
        }
        if (form.getPriority() == null || form.getStatus() == null) {
            throw new IllegalArgumentException("Выберите приоритет и статус задачи.");
        }

        User assignee = null;
        if (form.getAssigneeId() != null) {
            Optional<ProjectMember> member = memberRepository.findByProjectIdAndUserId(
                    task.getProject().getId(), form.getAssigneeId());
            if (member.isEmpty() || member.get().getStatus() != MembershipStatus.ACTIVE) {
                throw new IllegalArgumentException("Исполнитель должен быть активным участником этого проекта.");
            }
            assignee = member.get().getUser();
        }
        task.setTitle(form.getTitle());
        task.setDescription(form.getDescription());
        task.setAssignee(assignee);
        task.setDueDate(form.getDueDate());
        task.setPriority(form.getPriority());
        task.setStatus(form.getStatus());
    }
}
