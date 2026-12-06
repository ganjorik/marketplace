package com.innowise.marketplace.dto;

import com.innowise.marketplace.model.City;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class RegistrationForm {

    @NotBlank(message = "Укажите логин")
    @Size(min = 3, max = 50, message = "Логин: от 3 до 50 символов")
    @Pattern(regexp = "[A-Za-z0-9_]*", message = "Логин: только латинские буквы, цифры и _")
    private String username;

    @NotBlank(message = "Укажите пароль")
    @Size(min = 6, max = 50, message = "Пароль: от 6 до 50 символов")
    private String password;

    @NotBlank(message = "Повторите пароль")
    private String confirmPassword;

    @NotBlank(message = "Укажите имя")
    @Size(max = 100, message = "Имя: не длиннее 100 символов")
    private String fullName;

    @Pattern(regexp = "(\\+?[0-9 ()-]{7,20})?", message = "Телефон: цифры, пробелы, скобки, дефис, + в начале")
    private String phone;

    @NotNull(message = "Выберите город")
    private City city;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getConfirmPassword() {
        return confirmPassword;
    }

    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public City getCity() {
        return city;
    }

    public void setCity(City city) {
        this.city = city;
    }
}