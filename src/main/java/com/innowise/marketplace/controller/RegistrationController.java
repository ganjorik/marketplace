package com.innowise.marketplace.controller;

import com.innowise.marketplace.dto.RegistrationForm;
import com.innowise.marketplace.exception.UsernameTakenException;
import com.innowise.marketplace.model.City;
import com.innowise.marketplace.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Objects;

@Controller
@RequestMapping("/register")
public class RegistrationController {

    private final UserService userService;

    public RegistrationController(UserService userService) {
        this.userService = userService;
    }

    @ModelAttribute("cities")
    public City[] cities() {
        return City.values();
    }

    @ModelAttribute("form")
    public RegistrationForm form() {
        return new RegistrationForm();
    }

    @GetMapping
    public String registerForm() {
        return "register";
    }

    @PostMapping
    public String register(@Valid @ModelAttribute("form") RegistrationForm form, BindingResult errors) {
        if (!Objects.equals(form.getPassword(), form.getConfirmPassword())) {
            errors.rejectValue("confirmPassword", "mismatch", "Пароли не совпадают");
        }
        if (errors.hasErrors()) {
            return "register";
        }
        try {
            userService.register(form);
        } catch (UsernameTakenException e) {
            errors.rejectValue("username", "taken", "Этот логин уже занят");
            return "register";
        }
        return "redirect:/login?registered";
    }
}