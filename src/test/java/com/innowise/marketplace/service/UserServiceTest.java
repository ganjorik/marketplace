package com.innowise.marketplace.service;

import com.innowise.marketplace.dto.RegistrationForm;
import com.innowise.marketplace.exception.UsernameTakenException;
import com.innowise.marketplace.model.City;
import com.innowise.marketplace.model.User;
import com.innowise.marketplace.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void registerSavesUserWithEncodedPassword() {
        RegistrationForm form = form("denis", "secret123", "+375 29 123-45-67");
        when(userRepository.existsByUsername("denis")).thenReturn(false);
        when(passwordEncoder.encode("secret123")).thenReturn("ENCODED");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User user = userService.register(form);

        assertThat(user.getUsername()).isEqualTo("denis");
        assertThat(user.getPassword()).isEqualTo("ENCODED");
        assertThat(user.getCity()).isEqualTo(City.MINSK);
        verify(userRepository).save(user);
    }

    @Test
    void registerRejectsTakenUsername() {
        RegistrationForm form = form("denis", "secret123", null);
        when(userRepository.existsByUsername("denis")).thenReturn(true);

        assertThatThrownBy(() -> userService.register(form))
                .isInstanceOf(UsernameTakenException.class);

        verify(userRepository, never()).save(any());
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void registerStoresBlankPhoneAsNull() {
        RegistrationForm form = form("denis", "secret123", "   ");
        when(passwordEncoder.encode("secret123")).thenReturn("ENCODED");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User user = userService.register(form);

        assertThat(user.getPhone()).isNull();
    }

    private RegistrationForm form(String username, String password, String phone) {
        RegistrationForm form = new RegistrationForm();
        form.setUsername(username);
        form.setPassword(password);
        form.setConfirmPassword(password);
        form.setFullName("Денис");
        form.setPhone(phone);
        form.setCity(City.MINSK);
        return form;
    }
}