package ru.vladimir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.UUID;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import ru.vladimir.dto.UserRequest;
import ru.vladimir.model.Comment;
import ru.vladimir.model.ProjectMember;
import ru.vladimir.model.Task;
import ru.vladimir.model.User;
import ru.vladimir.model.Role;
import ru.vladimir.repository.CommentRepository;
import ru.vladimir.repository.ProjectMemberRepository;
import ru.vladimir.repository.ProjectRepository;
import ru.vladimir.repository.TaskRepository;
import ru.vladimir.repository.UserRepository;
import ru.vladimir.repository.ReportRepository;
import ru.vladimir.service.UserService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ProjectUiTest {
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
    @Autowired
    private TaskRepository taskRepository;
    @Autowired
    private CommentRepository commentRepository;
    @Autowired
    private ReportRepository reportRepository;

    private ChromeDriver driver;
    private User manager;
    private User member;
    private Long projectId;
    private Long reportId;

    @BeforeEach
    void setUp() {
        manager = userService.addUser(new UserRequest("ui-" + UUID.randomUUID(), "Иван", "Руководитель", "test-password"));
        member = userService.addUser(new UserRequest("ui-" + UUID.randomUUID(), "Анна", "Участник", "test-password"));
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new", "--window-size=1280,1000");
        driver = new ChromeDriver(options);
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
        if (projectId != null) {
            for (Task task : taskRepository.findAllByProjectIdOrderById(projectId)) {
                for (Comment comment : commentRepository.findAllByTaskIdOrderByCreatedAtAscIdAsc(task.getId())) {
                    commentRepository.deleteById(comment.getId());
                }
                taskRepository.deleteById(task.getId());
            }
            for (ProjectMember projectMember : memberRepository.findAll()) {
                if (projectMember.getProject().getId().equals(projectId)) {
                    memberRepository.deleteById(projectMember.getId());
                }
            }
            projectRepository.deleteById(projectId);
        }
        if (reportId != null) {
            reportRepository.deleteById(reportId);
        }
        if (member != null) {
            userRepository.deleteById(member.getId());
        }
        if (manager != null) {
            userRepository.deleteById(manager.getId());
        }
    }

    @Test
    void managerCreatesProjectAndMemberCompletesTask() throws Exception {
        String baseUrl = "http://localhost:" + port;
        login(manager);
        driver.findElement(By.linkText("Создать проект")).click();
        driver.findElement(By.id("name")).sendKeys("Внутренний портал");
        driver.findElement(By.id("description")).sendKeys("Проект небольшой команды");
        submit(By.cssSelector("main > form button[type='submit']"));
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.presenceOfElementLocated(By.id("login")));
        String projectUrl = driver.getCurrentUrl();
        projectId = Long.valueOf(projectUrl.substring(projectUrl.lastIndexOf('/') + 1));
        new Select(driver.findElement(By.id("status"))).selectByValue("IN_PROGRESS");
        submit(By.cssSelector("form[action='/ui/projects/" + projectId + "'] button"));
        driver.findElement(By.id("login")).sendKeys(member.getLogin());
        submit(By.cssSelector("form[action$='/members'] button"));
        assertTrue(driver.findElement(By.cssSelector("table[aria-label='Участники проекта']")).getText().contains(member.getLogin()));

        driver.findElement(By.linkText("Создать задачу")).click();
        driver.findElement(By.id("title")).sendKeys("Подготовить форму входа");
        new Select(driver.findElement(By.id("assigneeId"))).selectByValue(member.getId().toString());
        new Select(driver.findElement(By.id("priority"))).selectByValue("HIGH");
        submit(By.cssSelector("main > form button[type='submit']"));
        String taskUrl = driver.getCurrentUrl();
        assertEquals("Новая", driver.findElement(By.id("task-status")).getText());
        driver.findElement(By.linkText("Редактировать задачу")).click();
        driver.findElement(By.id("description")).sendKeys("Добавить проверку логина и пароля.");
        submit(By.cssSelector("main > form button[type='submit']"));
        assertEquals("Добавить проверку логина и пароля.", driver.findElement(By.id("task-description")).getText());
        submit(By.cssSelector("form[action='/logout'] button"));

        login(member);
        driver.findElement(By.linkText("Мои задачи")).click();
        assertEquals("Мои задачи", driver.findElement(By.tagName("h1")).getText());
        driver.findElement(By.linkText("Подготовить форму входа")).click();
        new Select(driver.findElement(By.id("status"))).selectByValue("COMPLETED");
        submit(By.cssSelector("form[action$='/status'] button"));
        driver.findElement(By.id("text")).sendKeys("<b>Готово</b>");
        submit(By.cssSelector("form[action$='/comments'] button"));
        assertEquals("Завершена", driver.findElement(By.id("task-status")).getText());
        assertEquals("<b>Готово</b>", driver.findElement(By.cssSelector(".comment .description")).getText());

        driver.get(taskUrl + "/edit");
        assertEquals("Недостаточно прав для этого действия.", driver.findElement(By.cssSelector("[role='alert']")).getText());
        driver.get(projectUrl);
        Files.copy(driver.getScreenshotAs(OutputType.FILE).toPath(), Path.of("target", "project-member-page.png"),
                StandardCopyOption.REPLACE_EXISTING);
        submit(By.cssSelector("form[action='/logout'] button"));

        login(manager);
        driver.get(taskUrl);
        assertEquals("Завершена", driver.findElement(By.id("task-status")).getText());
        assertTrue(driver.findElement(By.cssSelector(".comment")).getText().contains("Анна Участник"));
        Files.copy(driver.getScreenshotAs(OutputType.FILE).toPath(), Path.of("target", "project-task-page.png"),
                StandardCopyOption.REPLACE_EXISTING);
        driver.get(projectUrl);
        new Select(driver.findElement(By.id("managerId"))).selectByValue(member.getId().toString());
        submit(By.cssSelector("form[action$='/manager'] button"));
        assertTrue(driver.findElements(By.linkText("Создать задачу")).isEmpty());
        submit(By.cssSelector("form[action='/logout'] button"));
        login(member);
        driver.get(projectUrl);
        driver.findElement(By.linkText("Удалить проект")).click();
        submit(By.cssSelector("main > form button[type='submit']"));
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlToBe(baseUrl + "/ui/projects"));
        driver.get(taskUrl);
        assertEquals("Запрошенные данные не найдены.", driver.findElement(By.cssSelector("[role='alert']")).getText());
    }

    @Test
    void registrationKeepsEnteredNamesOnDuplicateLogin() {
        driver.get("http://localhost:" + port + "/registration");
        driver.findElement(By.name("login")).sendKeys(manager.getLogin());
        driver.findElement(By.name("firstName")).sendKeys("Сохранить имя");
        driver.findElement(By.name("lastName")).sendKeys("Сохранить фамилию");
        driver.findElement(By.name("password")).sendKeys("test-password");
        submit(By.cssSelector("input[type='submit']"));
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[role='alert']")));
        assertEquals("Сохранить имя", driver.findElement(By.name("firstName")).getDomProperty("value"));
        assertEquals(manager.getLogin(), driver.findElement(By.name("login")).getDomProperty("value"));
        assertEquals("", driver.findElement(By.name("password")).getDomProperty("value"));
    }

    @Test
    void administratorEditsUserAndCreatesReport() throws Exception {
        manager.setRole(Role.ADMIN);
        userRepository.save(manager);
        login(manager);
        driver.findElement(By.linkText("Пользователи")).click();
        driver.get("http://localhost:" + port + "/admin/users/" + member.getId() + "/edit");
        driver.findElement(By.id("lastName")).clear();
        driver.findElement(By.id("lastName")).sendKeys("Новая фамилия");
        submit(By.cssSelector("main > form button[type='submit']"));
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlToBe("http://localhost:" + port + "/admin/users"));
        Files.copy(driver.getScreenshotAs(OutputType.FILE).toPath(), Path.of("target", "admin-user-result.png"),
                StandardCopyOption.REPLACE_EXISTING);
        assertEquals("Новая фамилия", userRepository.findById(member.getId()).orElseThrow().getLastName());
        driver.findElement(By.linkText("Отчёты")).click();
        submit(By.cssSelector("main > form button[type='submit']"));
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlMatches("http://localhost:" + port + "/admin/reports/\\d+"));
        reportId = Long.valueOf(driver.getCurrentUrl().substring(driver.getCurrentUrl().lastIndexOf('/') + 1));
        new WebDriverWait(driver, Duration.ofSeconds(15)).until(browser -> {
            browser.navigate().refresh();
            return browser.findElement(By.tagName("h1")).getText().equals("Отчёт о работе приложения");
        });
        assertTrue(driver.getPageSource().contains("Зарегистрировано пользователей"));
        driver.findElement(By.linkText("Все проекты")).click();
        submit(By.cssSelector("form[action='/logout'] button"));
        login(member);
        assertEquals("Проекты", driver.findElement(By.tagName("h1")).getText());
    }

    /** Отправляет форму и ждёт, пока сервер заменит страницу новым ответом. */
    private void submit(By locator) {
        WebElement button = driver.findElement(locator);
        button.click();
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.stalenessOf(button));
    }

    private void login(User user) {
        String baseUrl = "http://localhost:" + port;
        driver.get(baseUrl + "/login");
        driver.findElement(By.name("username")).sendKeys(user.getLogin());
        driver.findElement(By.name("password")).sendKeys("test-password");
        submit(By.cssSelector("input[type='submit']"));
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlToBe(baseUrl + "/ui/projects"));
    }
}
