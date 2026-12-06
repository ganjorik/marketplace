package com.innowise.marketplace.service;

import com.innowise.marketplace.dto.RegistrationForm;
import com.innowise.marketplace.exception.UserNotFoundException;
import com.innowise.marketplace.exception.UsernameTakenException;
import com.innowise.marketplace.model.User;
import com.innowise.marketplace.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User register(RegistrationForm form) {
        if (userRepository.existsByUsername(form.getUsername())) {
            throw new UsernameTakenException(form.getUsername());
        }
        String phone = form.getPhone() == null || form.getPhone().isBlank()
                ? null
                : form.getPhone().trim();
        User user = new User(
                form.getUsername(),
                passwordEncoder.encode(form.getPassword()),
                form.getFullName().trim(),
                phone,
                form.getCity());
        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public User getById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public User getByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalStateException("User '" + username + "' not found"));
    }
}