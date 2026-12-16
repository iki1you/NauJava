package ru.vladimir.dto;

import ru.vladimir.model.User;

/** Поля регистрации и формы пользователя в разделе администратора. */
public class UserForm {
    private String login;
    private String firstName;
    private String lastName;
    private String password;

    /** Создаёт пустую форму для ввода. */
    public UserForm() {
    }

    /** Заполняет форму данными существующей записи. */
    public UserForm(User user) {
        login = user.getLogin();
        firstName = user.getFirstName();
        lastName = user.getLastName();
    }

    /** Возвращает логин. */
    public String getLogin() {
        return login;
    }

    /** Устанавливает логин. */
    public void setLogin(String login) {
        this.login = login;
    }

    /** Возвращает имя пользователя. */
    public String getFirstName() {
        return firstName;
    }

    /** Устанавливает имя пользователя. */
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    /** Возвращает фамилию пользователя. */
    public String getLastName() {
        return lastName;
    }

    /** Устанавливает фамилию пользователя. */
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    /** Возвращает пароль из формы. */
    public String getPassword() {
        return password;
    }

    /** Устанавливает пароль из формы. */
    public void setPassword(String password) {
        this.password = password;
    }
}
