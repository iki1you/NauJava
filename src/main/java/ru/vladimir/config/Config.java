package ru.vladimir.config;

import java.util.Scanner;
import ru.vladimir.command.CommandProcessor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Название, версия приложения и необязательный консольный ввод. */
@Configuration
public class Config {
    @Value("${app.name}")
    private String appName;

    @Value("${app.version}")
    private String appVersion;

    /** Создаёт цикл чтения консольных команд, если он включён настройкой. */
    @Bean
    @ConditionalOnProperty(name = "app.console.enabled", havingValue = "true")
    public CommandLineRunner commandScanner(CommandProcessor commandProcessor) {
        return args -> {
            try (Scanner scanner = new Scanner(System.in)) {
                System.out.println("Введите команду. 'exit' для выхода.");
                System.out.println("Команды: create, read, list, list-status, update, delete.");

                while (true) {
                    System.out.print("> ");
                    String input = scanner.nextLine();

                    if ("exit".equalsIgnoreCase(input.trim())) {
                        System.out.println("Выход из программы...");
                        break;
                    }

                    commandProcessor.processCommand(input);
                }
            }

            System.exit(0);
        };
    }

    /** Возвращает название приложения. */
    public String getAppName() {
        return appName;
    }

    /** Возвращает версию приложения. */
    public String getAppVersion() {
        return appVersion;
    }
}
