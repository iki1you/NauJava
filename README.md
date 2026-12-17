# Система управления проектами

Индивидуальный итоговый проект курса Naumen. Автор: Киржацкий Владимир Александрович.
Веб-приложение для небольших команд на Java 21, Spring Boot, Thymeleaf и PostgreSQL.
Интерфейс использует Bootstrap с локальными стилями.

## Запуск

Запустите Docker Desktop с Linux-контейнерами и выполните из корня проекта:

```powershell
docker compose up -d --build
docker compose logs -f app
```

Дождитесь сообщения `Started NauJavaApplication` и откройте [вход](http://localhost:8080/login).
Ctrl+C завершает просмотр журнала. Остановка приложения: `docker compose stop`.
Данные PostgreSQL и журналы сохраняются между запусками.

## Правила работы

- Создатель проекта становится руководителем. Он добавляет участников по логину и назначает задачи.
- Исполнитель видит назначения в разделе «Мои задачи», начинает и завершает задачи, оставляет комментарии.
- Руководитель может передать управление участнику, закрыть проект, открыть его заново или удалить.
- При исключении участника назначения снимаются, комментарии сохраняются. При повторном добавлении доступ к проекту восстанавливается.
- Список проектов разбит на страницы и фильтруется по статусу. Время создания проектов и комментариев отображается в часовом поясе браузера.

## Администратор

Если в базе ещё нет администратора, приложение создаёт его при запуске.
При запуске через Docker Compose логин `admin`, пароль `naujava-demo-admin`.
Обычная учётная запись создаётся на [странице регистрации](http://localhost:8080/registration).

Для первого запуска можно задать свои `ADMIN_LOGIN` и `ADMIN_PASSWORD` в окружении.
При запуске из IDE или JAR без `ADMIN_PASSWORD` случайный пароль выводится в консоль при создании учётной записи.
Если логин занят обычным пользователем, укажите свободный `ADMIN_LOGIN`. При наличии администратора используются его прежние данные.

Администратор управляет пользователями и формирует отчёт по проектам. После входа доступны
[Swagger UI](http://localhost:8080/swagger-ui/index.html) и [Java Melody](http://localhost:8080/admin/monitoring).

## Проверка

Используйте отдельную PostgreSQL. Браузерные тесты запускают Google Chrome через ChromeDriver.

```powershell
docker run --name naujava-test -e POSTGRES_DB=naujava_tests -e POSTGRES_USER=nau -e POSTGRES_PASSWORD=nau -p 127.0.0.1:15432:5432 -d postgres:17-alpine
docker exec naujava-test pg_isready -U nau -d naujava_tests
```

После ответа `accepting connections` выполните:

```powershell
$env:DB_URL = 'jdbc:postgresql://localhost:15432/naujava_tests'
$env:DB_USERNAME = 'nau'
$env:DB_PASSWORD = 'nau'
mvn test
```

Повторный запуск базы для тестов: `docker start naujava-test`.

## Структура кода

`controller` обрабатывает запросы, `service` выполняет бизнес-операции, `repository` обращается к базе.
Сущности находятся в `model`, данные форм — в `dto`, HTML-страницы — в `src/main/resources/templates`.
