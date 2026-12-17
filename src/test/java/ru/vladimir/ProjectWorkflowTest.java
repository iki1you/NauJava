package ru.vladimir;

import java.time.LocalDate;
import java.util.NoSuchElementException;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import jakarta.persistence.EntityManager;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;
import ru.vladimir.dto.TaskForm;
import ru.vladimir.dto.UserRequest;
import ru.vladimir.model.MembershipStatus;
import ru.vladimir.model.AppUserDetails;
import ru.vladimir.model.Project;
import ru.vladimir.model.ProjectMember;
import ru.vladimir.model.ProjectRole;
import ru.vladimir.model.ProjectStatus;
import ru.vladimir.model.Role;
import ru.vladimir.model.Task;
import ru.vladimir.model.TaskStatus;
import ru.vladimir.model.User;
import ru.vladimir.repository.ProjectMemberRepository;
import ru.vladimir.repository.ProjectRepository;
import ru.vladimir.repository.TaskRepository;
import ru.vladimir.repository.UserRepository;
import ru.vladimir.service.ProjectService;
import ru.vladimir.service.TaskService;
import ru.vladimir.service.UserService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class ProjectWorkflowTest {
    @Autowired
    private ProjectService projectService;
    @Autowired
    private TaskService taskService;
    @Autowired
    private UserService userService;
    @Autowired
    private ProjectRepository projectRepository;
    @Autowired
    private ProjectMemberRepository memberRepository;
    @Autowired
    private TaskRepository taskRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private EntityManager entityManager;

    private User manager;
    private User member;
    private User outsider;
    private Project project;

    @BeforeEach
    void setUp() {
        manager = createUser();
        member = createUser();
        outsider = createUser();
        login(manager);
        project = projectService.createProject("Внутренний портал", "Проект команды");
    }

    @AfterEach
    void clearLogin() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void creatorBecomesManagerAndCanUpdateProject() {
        ProjectMember savedMember = memberRepository.findByProjectIdAndUserId(project.getId(), manager.getId()).orElseThrow();
        assertEquals(ProjectRole.MANAGER, savedMember.getRole());
        assertEquals(MembershipStatus.ACTIVE, savedMember.getStatus());
        projectService.updateProject(project.getId(), "Новое имя", "Описание", ProjectStatus.IN_PROGRESS, project.getVersion());
        assertEquals("Новое имя", projectService.findById(project.getId()).getName());
        assertTrue(projectService.findAllByStatus(ProjectStatus.IN_PROGRESS).contains(project));
        assertFalse(projectService.findAllByStatus(ProjectStatus.NEW).contains(project));
    }

    @Test
    void participantWorksOnAssignedTaskAndCommentUsesCurrentAuthor() {
        projectService.addMember(project.getId(), member.getLogin());
        TaskForm form = taskForm();
        form.setAssigneeId(member.getId());
        form.setDueDate(LocalDate.of(2026, 12, 31));
        Task task = taskService.create(project.getId(), form);

        login(member);
        assertTrue(projectService.findAll().contains(project));
        taskService.changeStatus(project.getId(), task.getId(), TaskStatus.IN_PROGRESS);
        taskService.addComment(project.getId(), task.getId(), "Подготовил форму входа.");
        taskService.changeStatus(project.getId(), task.getId(), TaskStatus.COMPLETED);

        assertEquals(TaskStatus.COMPLETED, taskRepository.findById(task.getId()).orElseThrow().getStatus());
        assertEquals(LocalDate.of(2026, 12, 31), task.getDueDate());
        assertEquals(member.getId(), taskService.findComments(project.getId(), task.getId()).get(0).getAuthor().getId());
    }

    @Test
    void outsiderCannotReadProjectOrSearchItsTasks() {
        Task task = taskService.create(project.getId(), taskForm());
        login(outsider);

        assertFalse(projectService.findAll().contains(project));
        assertTrue(taskService.findByProjectName(project.getName()).isEmpty());
        assertThrows(NoSuchElementException.class, () -> projectService.findById(project.getId()));
        assertThrows(NoSuchElementException.class, () -> taskService.findById(project.getId(), task.getId()));
        assertThrows(NoSuchElementException.class, () -> taskService.addComment(project.getId(), task.getId(), "Текст"));
    }

    @Test
    void memberCannotManageProjectOrSomeoneElsesTask() {
        projectService.addMember(project.getId(), member.getLogin());
        Task task = taskService.create(project.getId(), taskForm());
        login(member);

        assertThrows(AccessDeniedException.class,
                () -> projectService.updateProject(project.getId(), "Чужое имя", "", ProjectStatus.NEW, project.getVersion()));
        assertThrows(AccessDeniedException.class, () -> projectService.addMember(project.getId(), outsider.getLogin()));
        assertThrows(AccessDeniedException.class, () -> taskService.create(project.getId(), taskForm()));
        assertThrows(AccessDeniedException.class,
                () -> taskService.changeStatus(project.getId(), task.getId(), TaskStatus.COMPLETED));
    }

    @Test
    void removalUnassignsTasksAndRejoinReusesMembership() {
        projectService.addMember(project.getId(), member.getLogin());
        Long membershipId = memberRepository.findByProjectIdAndUserId(project.getId(), member.getId()).orElseThrow().getId();
        TaskForm form = taskForm();
        form.setAssigneeId(member.getId());
        Task task = taskService.create(project.getId(), form);
        login(member);
        taskService.addComment(project.getId(), task.getId(), "Комментарий участника");
        login(manager);
        projectService.removeMember(project.getId(), member.getId());

        assertNull(taskRepository.findById(task.getId()).orElseThrow().getAssignee());
        login(member);
        assertThrows(NoSuchElementException.class, () -> taskService.findById(project.getId(), task.getId()));
        login(manager);
        projectService.addMember(project.getId(), member.getLogin());
        assertEquals(membershipId, memberRepository.findByProjectIdAndUserId(project.getId(), member.getId()).orElseThrow().getId());
        assertEquals(2, projectService.findMembers(project.getId()).size());
        assertEquals(1, taskService.findComments(project.getId(), task.getId()).size());
    }

    @Test
    void deletedProjectAndItsTasksDisappearEvenForAdministrator() {
        Task task = taskService.create(project.getId(), taskForm());
        projectService.deleteById(project.getId());
        manager.setRole(Role.ADMIN);
        userRepository.save(manager);

        assertFalse(projectService.findAll().contains(project));
        assertTrue(taskService.findByProjectName(project.getName()).isEmpty());
        assertThrows(NoSuchElementException.class, () -> projectService.findById(project.getId()));
        assertThrows(NoSuchElementException.class, () -> taskService.findById(project.getId(), task.getId()));
    }

    @Test
    void administratorCanManageOldProjectWithoutMembers() {
        Project oldProject = new Project();
        oldProject.setName("Проект из практической работы");
        projectRepository.save(oldProject);
        manager.setRole(Role.ADMIN);
        userRepository.save(manager);

        projectService.updateProject(oldProject.getId(), "Обновлённый проект", "", ProjectStatus.IN_PROGRESS, oldProject.getVersion());
        assertTrue(projectService.findAll().contains(oldProject));
        assertEquals(ProjectStatus.IN_PROGRESS, oldProject.getStatus());
    }

    @Test
    void duplicateMemberAndInvalidAssigneeAreRejected() {
        projectService.addMember(project.getId(), member.getLogin());
        assertThrows(IllegalArgumentException.class, () -> projectService.addMember(project.getId(), member.getLogin()));
        assertThrows(IllegalArgumentException.class, () -> projectService.removeMember(project.getId(), manager.getId()));
        TaskForm form = taskForm();
        form.setAssigneeId(outsider.getId());
        assertThrows(IllegalArgumentException.class, () -> taskService.create(project.getId(), form));
        assertTrue(taskRepository.findAllByProjectIdOrderById(project.getId()).isEmpty());
    }

    @Test
    void participantCannotCancelTaskAndBlankCommentsAreRejected() {
        projectService.addMember(project.getId(), member.getLogin());
        TaskForm form = taskForm();
        form.setAssigneeId(member.getId());
        Task task = taskService.create(project.getId(), form);
        login(member);
        assertThrows(AccessDeniedException.class,
                () -> taskService.changeStatus(project.getId(), task.getId(), TaskStatus.CANCELLED));
        assertThrows(IllegalArgumentException.class, () -> taskService.addComment(project.getId(), task.getId(), "   "));
        assertEquals(TaskStatus.NEW, task.getStatus());
        assertTrue(taskService.findComments(project.getId(), task.getId()).isEmpty());
    }

    private User createUser() {
        return userService.addUser(new UserRequest(UUID.randomUUID().toString(), "Иван", "Иванов", "test-password"));
    }

    private TaskForm taskForm() {
        TaskForm form = new TaskForm();
        form.setTitle("Подготовить форму входа");
        return form;
    }

    private void login(User user) {
        AppUserDetails details = new AppUserDetails(user);
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                details, null, details.getAuthorities()));
    }

    @Test
    void staleFormDoesNotOverwriteCompletedTask() {
        Task task = taskService.create(project.getId(), taskForm());
        entityManager.flush();
        TaskForm oldForm = new TaskForm(task);
        oldForm.setDescription("Изменение из старой вкладки");
        taskService.changeStatus(project.getId(), task.getId(), TaskStatus.COMPLETED);
        entityManager.flush();

        assertThrows(ObjectOptimisticLockingFailureException.class,
                () -> taskService.update(project.getId(), task.getId(), oldForm));
        assertEquals(TaskStatus.COMPLETED, task.getStatus());
        assertNull(task.getDescription());
    }

    @Test
    void closedProjectIsReadOnlyUntilManagerReopensIt() {
        Task task = taskService.create(project.getId(), taskForm());
        projectService.updateProject(project.getId(), project.getName(), "", ProjectStatus.COMPLETED, project.getVersion());
        entityManager.flush();
        assertThrows(IllegalArgumentException.class, () -> taskService.create(project.getId(), taskForm()));
        assertThrows(IllegalArgumentException.class, () -> taskService.addComment(project.getId(), task.getId(), "Текст"));
        assertThrows(IllegalArgumentException.class, () -> projectService.addMember(project.getId(), member.getLogin()));

        projectService.updateProject(project.getId(), project.getName(), "", ProjectStatus.IN_PROGRESS, project.getVersion());
        assertFalse(project.isClosed());
        assertEquals("Подготовить форму входа", taskService.create(project.getId(), taskForm()).getTitle());
    }

    @Test
    void onlyManagerCanReopenCancelledTask() {
        projectService.addMember(project.getId(), member.getLogin());
        TaskForm form = taskForm();
        form.setAssigneeId(member.getId());
        Task task = taskService.create(project.getId(), form);
        taskService.changeStatus(project.getId(), task.getId(), TaskStatus.CANCELLED);
        login(member);
        assertThrows(AccessDeniedException.class,
                () -> taskService.changeStatus(project.getId(), task.getId(), TaskStatus.IN_PROGRESS));
        login(manager);
        taskService.changeStatus(project.getId(), task.getId(), TaskStatus.IN_PROGRESS);
        assertEquals(TaskStatus.IN_PROGRESS, task.getStatus());
    }

    @Test
    void managementTransferChangesPermissions() {
        projectService.addMember(project.getId(), member.getLogin());
        projectService.transferManagement(project.getId(), member.getId());
        assertThrows(AccessDeniedException.class, () -> taskService.create(project.getId(), taskForm()));
        login(member);
        assertEquals("Подготовить форму входа", taskService.create(project.getId(), taskForm()).getTitle());
        projectService.removeMember(project.getId(), manager.getId());
        assertEquals(1, projectService.findMembers(project.getId()).size());
    }

    @Test
    void myTasksFiltersByStatusAndOverdueDate() {
        projectService.addMember(project.getId(), member.getLogin());
        TaskForm form = taskForm();
        form.setAssigneeId(member.getId());
        form.setDueDate(LocalDate.now().minusDays(1));
        Task task = taskService.create(project.getId(), form);
        login(member);
        assertEquals(1, taskService.findMyTasks(TaskStatus.NEW, true).size());
        assertTrue(task.isOverdue());
        taskService.changeStatus(project.getId(), task.getId(), TaskStatus.COMPLETED);
        assertTrue(taskService.findMyTasks(null, true).isEmpty());
        assertEquals(1, taskService.findMyTasks(TaskStatus.COMPLETED, false).size());
    }
}
