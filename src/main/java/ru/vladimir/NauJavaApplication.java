package ru.vladimir;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Точка запуска веб-приложения Spring Boot. */
@SpringBootApplication
public class NauJavaApplication {
    /** Запускает Spring Boot и встроенный веб-сервер. */
    public static void main(String[] args) {
        SpringApplication.run(NauJavaApplication.class, args);
    }
}
