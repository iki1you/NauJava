package ru.vladimir.service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import jakarta.annotation.PostConstruct;
import ru.vladimir.config.Config;
import ru.vladimir.model.Project;
import ru.vladimir.model.ProjectMember;
import ru.vladimir.model.ProjectRole;
import ru.vladimir.model.ProjectStatus;
import ru.vladimir.model.MembershipStatus;
import ru.vladimir.model.Role;
import ru.vladimir.model.Task;
import ru.vladimir.model.User;
import ru.vladimir.repository.ProjectMemberRepository;
import ru.vladimir.repository.ProjectRepository;
import ru.vladimir.repository.TaskRepository;
import ru.vladimir.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

/** Управление проектами и их составом с проверкой прав текущего пользователя. */
@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {
    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository memberRepository;
    private final UserRepository userRepository;
    private final TaskRepository taskRepository;
    private final CurrentUserService currentUserService;
    private final ProjectAccessService projectAccessService;
    private final Config config;

    /** Получает зависимости, которые Spring передаёт при создании объекта. */
    public ProjectServiceImpl(ProjectRepository projectRepository, ProjectMemberRepository memberRepository,
            UserRepository userRepository, TaskRepository taskRepository, CurrentUserService currentUserService,
            ProjectAccessService projectAccessService, Config config) {
        this.projectRepository = projectRepository;
        this.memberRepository = memberRepository;
        this.userRepository = userRepository;
        this.taskRepository = taskRepository;
        this.currentUserService = currentUserService;
        this.projectAccessService = projectAccessService;
        this.config = config;
    }

    /** Выводит название и версию приложения после создания сервиса. */
    @PostConstruct
    public void init() {
        System.out.println(config.getAppName() + " initialized version: " + config.getAppVersion());
    }

    /** Создаёт проект и активное членство его руководителя в одной транзакции. */
    @Override
    public Project createProject(String name, String description) {
        validateProject(name, ProjectStatus.NEW);
        User user = currentUserService.getCurrentUser();
        Project project = new Project();
        project.setName(name);
        project.setDescription(description);
        projectRepository.save(project);

        ProjectMember member = new ProjectMember();
        member.setProject(project);
        member.setUser(user);
        member.setRole(ProjectRole.MANAGER);
        memberRepository.save(member);
        return project;
    }

    /** Возвращает неудалённый проект после проверки доступа. */
    @Override
    @Transactional(readOnly = true)
    public Project findById(Long id) {
        return projectAccessService.findById(id);
    }

    /** Возвращает неудалённые проекты, доступные текущему пользователю. */
    @Override
    @Transactional(readOnly = true)
    public List<Project> findAll() {
        return findPage(null, Pageable.unpaged()).getContent();
    }

    /** Отбирает доступные текущему пользователю проекты по статусу. */
    @Override
    @Transactional(readOnly = true)
    public List<Project> findAllByStatus(ProjectStatus status) {
        if (status == null) {
            return List.of();
        }
        return findPage(status, Pageable.unpaged()).getContent();
    }

    /** Возвращает доступные проекты с учётом роли пользователя, статуса и номера страницы. */
    @Override
    @Transactional(readOnly = true)
    public Page<Project> findPage(ProjectStatus status, Pageable pageable) {
        User user = currentUserService.getCurrentUser();
        boolean admin = user.getRole() == Role.ADMIN;
        return projectRepository.findVisibleProjects(user.getId(), admin, MembershipStatus.ACTIVE, status, pageable);
    }

    /** Проверяет права и версию формы, затем сохраняет название, описание и статус проекта. */
    @Override
    public void updateProject(Long id, String name, String description, ProjectStatus status, Long version) {
        Project project = projectAccessService.findForUpdate(id);
        projectAccessService.requireManager(project);
        if (version == null || version != project.getVersion()) {
            throw new ObjectOptimisticLockingFailureException(Project.class, id);
        }
        if (project.isClosed() && (status == ProjectStatus.COMPLETED || status == ProjectStatus.CANCELLED)) {
            projectAccessService.requireOpen(project);
        }
        validateProject(name, status);
        project.setName(name);
        project.setDescription(description);
        project.setStatus(status);
        projectRepository.save(project);
    }

    /** Помечает проект удалённым после проверки прав руководителя. */
    @Override
    public void deleteById(Long id) {
        Project project = projectAccessService.findForUpdate(id);
        projectAccessService.requireManager(project);
        project.setDeletedAt(Instant.now());
        projectRepository.save(project);
    }

    /** Возвращает активных участников доступного проекта. */
    @Override
    @Transactional(readOnly = true)
    public List<ProjectMember> findMembers(Long id) {
        projectAccessService.findById(id);
        return memberRepository.findAllByProjectIdAndStatusOrderById(id, MembershipStatus.ACTIVE);
    }

    /** Добавляет пользователя по логину или восстанавливает его прежнее членство. */
    @Override
    public void addMember(Long id, String login) {
        Project project = projectAccessService.findForUpdate(id);
        projectAccessService.requireManager(project);
        projectAccessService.requireOpen(project);
        if (!StringUtils.hasText(login)) {
            throw new IllegalArgumentException("Укажите логин участника.");
        }
        Optional<User> user = userRepository.findByLogin(login.trim());
        if (user.isEmpty()) {
            throw new IllegalArgumentException("Пользователь с таким логином не найден.");
        }

        Optional<ProjectMember> existing = memberRepository.findByProjectIdAndUserId(id, user.get().getId());
        ProjectMember member;
        if (existing.isPresent()) {
            member = existing.get();
            if (member.getStatus() == MembershipStatus.ACTIVE) {
                throw new IllegalArgumentException("Этот пользователь уже состоит в проекте.");
            }
            member.setStatus(MembershipStatus.ACTIVE);
        } else {
            member = new ProjectMember();
            member.setProject(project);
            member.setUser(user.get());
        }
        memberRepository.save(member);
    }

    /** Делает членство неактивным и снимает назначения задач в одной транзакции. */
    @Override
    public void removeMember(Long id, Long userId) {
        Project project = projectAccessService.findForUpdate(id);
        projectAccessService.requireManager(project);
        projectAccessService.requireOpen(project);
        Optional<ProjectMember> existing = memberRepository.findByProjectIdAndUserId(id, userId);
        if (existing.isEmpty() || existing.get().getStatus() != MembershipStatus.ACTIVE) {
            throw new IllegalArgumentException("Участник не найден в проекте.");
        }
        ProjectMember member = existing.get();
        if (member.getRole() == ProjectRole.MANAGER) {
            throw new IllegalArgumentException("Сначала передайте руководство другому участнику.");
        }

        for (Task task : taskRepository.findAllByProjectIdAndAssigneeId(id, userId)) {
            task.setAssignee(null);
            taskRepository.save(task);
        }
        member.setStatus(MembershipStatus.LEFT);
        memberRepository.save(member);
    }

    /** Передаёт руководство активному участнику, оставляя прежнего руководителя участником. */
    @Override
    public void transferManagement(Long id, Long userId) {
        Project project = projectAccessService.findForUpdate(id);
        projectAccessService.requireManager(project);
        projectAccessService.requireOpen(project);
        Optional<ProjectMember> selected = memberRepository.findByProjectIdAndUserId(id, userId);
        if (selected.isEmpty() || selected.get().getStatus() != MembershipStatus.ACTIVE) {
            throw new IllegalArgumentException("Выберите активного участника проекта.");
        }
        if (selected.get().getRole() == ProjectRole.MANAGER) {
            throw new IllegalArgumentException("Этот пользователь уже руководит проектом.");
        }
        for (ProjectMember member : memberRepository.findAllByProjectIdAndStatusOrderById(id, MembershipStatus.ACTIVE)) {
            if (member.getRole() == ProjectRole.MANAGER) {
                member.setRole(ProjectRole.MEMBER);
                memberRepository.save(member);
            }
        }
        selected.get().setRole(ProjectRole.MANAGER);
        memberRepository.save(selected.get());
    }

    /** Проверяет обязательность названия, его длину и наличие статуса. */
    private void validateProject(String name, ProjectStatus status) {
        if (!StringUtils.hasText(name) || name.length() > 255) {
            throw new IllegalArgumentException("Укажите название проекта длиной до 255 символов.");
        }
        if (status == null) {
            throw new IllegalArgumentException("Выберите статус проекта.");
        }
    }
}
