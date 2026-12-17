package ru.vladimir.service;

import java.util.NoSuchElementException;
import java.util.Optional;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import ru.vladimir.model.MembershipStatus;
import ru.vladimir.model.Project;
import ru.vladimir.model.ProjectRole;
import ru.vladimir.model.Role;
import ru.vladimir.model.User;
import ru.vladimir.repository.ProjectMemberRepository;
import ru.vladimir.repository.ProjectRepository;

/** Общие правила доступа к проектам для страниц и бизнес-операций. */
@Service
public class ProjectAccessService {
    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository memberRepository;
    private final CurrentUserService currentUserService;

    /** Получает зависимости, которые Spring передаёт при создании объекта. */
    public ProjectAccessService(ProjectRepository projectRepository,
            ProjectMemberRepository memberRepository, CurrentUserService currentUserService) {
        this.projectRepository = projectRepository;
        this.memberRepository = memberRepository;
        this.currentUserService = currentUserService;
    }

    /** Находит неудалённый проект и проверяет право просмотра. */
    public Project findById(Long id) {
        Optional<Project> project = projectRepository.findByIdAndDeletedAtIsNull(id);
        if (project.isEmpty() || !canView(project.get())) {
            throw new NoSuchElementException("Проект не найден.");
        }
        return project.get();
    }

    /** Блокирует проект на время изменения внутри транзакции сервиса. */
    public Project findForUpdate(Long id) {
        Optional<Project> project = projectRepository.findActiveForUpdate(id);
        if (project.isEmpty() || !canView(project.get())) {
            throw new NoSuchElementException("Проект не найден.");
        }
        return project.get();
    }

    /** Проверяет активное членство или права администратора. */
    public boolean canView(Project project) {
        User user = currentUserService.getCurrentUser();
        if (user.getRole() == Role.ADMIN) {
            return true;
        }
        return memberRepository.existsByProjectIdAndUserIdAndStatus(
                project.getId(), user.getId(), MembershipStatus.ACTIVE);
    }

    /** Проверяет роль руководителя в проекте или права администратора. */
    public boolean canManage(Project project) {
        User user = currentUserService.getCurrentUser();
        if (user.getRole() == Role.ADMIN) {
            return true;
        }
        return memberRepository.existsByProjectIdAndUserIdAndStatusAndRole(
                project.getId(), user.getId(), MembershipStatus.ACTIVE, ProjectRole.MANAGER);
    }

    /** Запрещает изменение проекта обычному участнику. */
    public void requireManager(Project project) {
        if (!canManage(project)) {
            throw new AccessDeniedException("Это действие доступно руководителю проекта.");
        }
    }

    /** Закрытый проект можно просматривать или повторно открыть. */
    public void requireOpen(Project project) {
        if (project.isClosed()) {
            throw new IllegalArgumentException("Проект закрыт. Сначала руководитель должен открыть его заново.");
        }
    }
}
