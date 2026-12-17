package ru.vladimir;

import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import io.restassured.filter.session.SessionFilter;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import ru.vladimir.dto.UserRequest;
import ru.vladimir.model.Role;
import ru.vladimir.model.User;
import ru.vladimir.repository.UserRepository;
import ru.vladimir.service.UserService;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.endsWith;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Проверяет доступ к настоящему фильтру Java Melody через запущенный HTTP-сервер. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class MonitoringAccessTest {
    @LocalServerPort
    private int port;
    @Autowired
    private UserService userService;
    @Autowired
    private UserRepository userRepository;

    private User user;

    /** Удаляет только учётную запись, созданную текущей проверкой. */
    @AfterEach
    void tearDown() {
        if (user != null) {
            userRepository.deleteById(user.getId());
        }
    }

    /** Незарегистрированный посетитель сначала должен войти в систему. */
    @Test
    void anonymousVisitorIsSentToLogin() {
        given().port(port).accept("text/html").redirects().follow(false)
        .when().get("/admin/monitoring")
        .then().statusCode(302).header("Location", endsWith("/login"));
    }

    /** Обычному пользователю недоступны и страница, и её запросы с параметрами. */
    @Test
    void ordinaryUserCannotReadMonitoring() {
        RequestSpecification request = login(Role.USER);
        request.get("/admin/monitoring").then().statusCode(403);
        request.get("/admin/monitoring?part=threads").then().statusCode(403);
    }

    /** Администратор получает страницу библиотеки, а не только успешный HTTP-код. */
    @Test
    void administratorCanReadMonitoring() {
        String page = login(Role.ADMIN).get("/admin/monitoring")
                .then().statusCode(200).extract().asString();
        assertTrue(page.contains("JavaMelody"));
    }

    /** Создаёт пользователя нужной роли и выполняет вход с настоящим CSRF-токеном. */
    private RequestSpecification login(Role role) {
        user = userService.addUser(new UserRequest(
                "monitor-" + UUID.randomUUID(), "Test", "User", "test-password"));
        user.setRole(role);
        userRepository.save(user);

        SessionFilter session = new SessionFilter();
        String page = given().port(port).filter(session).get("/login").asString();
        Matcher csrf = Pattern.compile("name=\"_csrf\"[^>]*value=\"([^\"]+)\"").matcher(page);
        assertTrue(csrf.find());
        given().port(port).filter(session).redirects().follow(false)
                .formParam("username", user.getLogin()).formParam("password", "test-password")
                .formParam("_csrf", csrf.group(1))
        .when().post("/login")
        .then().statusCode(302);
        return given().port(port).filter(session).redirects().follow(false);
    }
}
