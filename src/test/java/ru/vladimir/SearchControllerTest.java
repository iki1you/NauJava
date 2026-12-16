package ru.vladimir;

import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import io.restassured.filter.session.SessionFilter;
import io.restassured.specification.RequestSpecification;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import ru.vladimir.dto.UserRequest;
import ru.vladimir.model.Project;
import ru.vladimir.model.ProjectMember;
import ru.vladimir.model.ProjectStatus;
import ru.vladimir.model.User;
import ru.vladimir.repository.ProjectRepository;
import ru.vladimir.repository.ProjectMemberRepository;
import ru.vladimir.repository.UserRepository;
import ru.vladimir.service.UserService;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class SearchControllerTest {
    @LocalServerPort
    private int port;

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private ProjectMemberRepository memberRepository;

    private User user;
    private User replacementUser;
    private Project project;
    private ProjectMember member;

    @AfterEach
    void tearDown() {
        if (member != null) {
            memberRepository.deleteById(member.getId());
        }
        if (project != null) {
            projectRepository.deleteById(project.getId());
        }
        if (user != null) {
            userRepository.deleteById(user.getId());
        }
        if (replacementUser != null) {
            userRepository.deleteById(replacementUser.getId());
        }
    }

    @Test
    void searchProjectsRejectsMissingStatus() {
        user = userService.addUser(new UserRequest(
                "api-" + UUID.randomUUID(), "Test", "User", "test-password"));

        authenticated()
        .when()
                .get("/api/search/projects")
        .then()
                .statusCode(400)
                .contentType("application/problem+json")
                .body("status", equalTo(400))
                .body("instance", equalTo("/api/search/projects"));
    }

    @Test
    void searchProjectsReturnsCreatedProjectAfterLogin() {
        String suffix = UUID.randomUUID().toString();
        user = userService.addUser(new UserRequest("api-" + suffix, "Test", "User", "test-password"));

        project = new Project();
        project.setName("API " + suffix);
        project.setStatus(ProjectStatus.NEW);
        project = projectRepository.save(project);

        member = new ProjectMember();
        member.setProject(project);
        member.setUser(user);
        member = memberRepository.save(member);

        authenticated()
                .queryParam("status", "NEW")
        .when()
                .get("/api/search/projects")
        .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("name", hasItem(project.getName()))
                .body("status", everyItem(equalTo("NEW")));
    }

    @Test
    void searchProjectsRejectsUnknownStatus() {
        user = userService.addUser(new UserRequest(
                "api-" + UUID.randomUUID(), "Test", "User", "test-password"));

        authenticated()
                .queryParam("status", "UNKNOWN")
        .when()
                .get("/api/search/projects")
        .then()
                .statusCode(400)
                .contentType("application/problem+json")
                .body("status", equalTo(400))
                .body("instance", equalTo("/api/search/projects"));
    }

    @Test
    void outsiderCannotOpenOrFindAnotherProject() {
        user = userService.addUser(new UserRequest("api-" + UUID.randomUUID(), "Test", "User", "test-password"));
        project = new Project();
        project.setName("Закрытый проект " + UUID.randomUUID());
        project = projectRepository.save(project);

        authenticated()
                .queryParam("status", "NEW")
        .when().get("/api/search/projects")
        .then().statusCode(200).body("name", not(hasItem(project.getName())));

        authenticated()
        .when().get("/ui/projects/" + project.getId())
        .then().statusCode(404);
    }

    @Test
    void directRepositoryEndpointsAreClosed() {
        user = userService.addUser(new UserRequest("api-" + UUID.randomUUID(), "Test", "User", "test-password"));
        for (String path : new String[] { "/projects", "/tasks", "/projectMembers", "/comments", "/departments", "/userDepartments" }) {
            authenticated()
            .when().get(path)
            .then().statusCode(404);
        }
    }

    @Test
    void ordinaryUserCannotAccessAdminPages() {
        user = userService.addUser(new UserRequest("api-" + UUID.randomUUID(), "Test", "User", "test-password"));
        for (String path : new String[] { "/users", "/api/reports/1", "/admin/users", "/admin/reports", "/actuator", "/actuator/env" }) {
            authenticated()
            .when().get(path)
            .then().statusCode(403);
        }
    }

    @Test
    void anonymousApiReturnsUnauthorized() {
        given().port(port).redirects().follow(false)
        .when().get("/api/search/projects?status=NEW")
        .then().statusCode(401);
    }

    @Test
    void reusedLoginDoesNotGiveOldSessionAccessToNewUserProject() {
        String oldLogin = "api-" + UUID.randomUUID();
        user = userService.addUser(new UserRequest(oldLogin, "Test", "User", "test-password"));
        RequestSpecification oldSession = authenticated();
        oldSession.get("/ui/projects").then().statusCode(200);
        userService.updateUser(user.getId(), new UserRequest(oldLogin + "x", null, null, null), true);
        replacementUser = userService.addUser(new UserRequest(oldLogin, "Other", "User", "new-password"));
        project = new Project();
        project.setName("Личный проект нового владельца логина");
        projectRepository.save(project);
        member = new ProjectMember();
        member.setProject(project);
        member.setUser(replacementUser);
        memberRepository.save(member);

        oldSession.accept("text/html").redirects().follow(false)
                .get("/ui/projects/" + project.getId()).then().statusCode(302);
    }

    private RequestSpecification authenticated() {
        SessionFilter session = new SessionFilter();
        String page = given().port(port).filter(session).get("/login").asString();
        Matcher csrf = Pattern.compile("name=\"_csrf\"[^>]*value=\"([^\"]+)\"").matcher(page);
        assertTrue(csrf.find());
        given().port(port).filter(session).redirects().follow(false)
                .formParam("username", user.getLogin()).formParam("password", "test-password")
                .formParam("_csrf", csrf.group(1))
        .when().post("/login")
        .then().statusCode(302);
        return given().port(port).filter(session);
    }
}
