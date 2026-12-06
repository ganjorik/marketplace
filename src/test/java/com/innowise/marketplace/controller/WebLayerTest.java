package com.innowise.marketplace.controller;

import com.innowise.marketplace.config.SecurityConfig;
import com.innowise.marketplace.repository.UserRepository;
import com.innowise.marketplace.service.ListingService;
import com.innowise.marketplace.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest
@Import(SecurityConfig.class)
class WebLayerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ListingService listingService;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private UserRepository userRepository;

    @Test
    void homePageIsPublic() throws Exception {
        when(listingService.search(any(), any(), any(), anyInt(), anyInt())).thenReturn(Page.empty());

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("home"));
    }

    @Test
    void newListingPageRedirectsGuestToLogin() throws Exception {
        mockMvc.perform(get("/listings/new"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @WithMockUser
    void newListingPageIsShownToLoggedInUser() throws Exception {
        mockMvc.perform(get("/listings/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("listing-form"));
    }

    @Test
    @WithMockUser
    void postWithoutCsrfTokenIsForbidden() throws Exception {
        mockMvc.perform(post("/listings/new"))
                .andExpect(status().isForbidden());
    }

    @Test
    void registrationWithDifferentPasswordsShowsError() throws Exception {
        mockMvc.perform(post("/register").with(csrf())
                        .param("username", "denis")
                        .param("password", "secret123")
                        .param("confirmPassword", "other123")
                        .param("fullName", "Денис")
                        .param("city", "MINSK"))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(model().attributeHasFieldErrors("form", "confirmPassword"));

        verifyNoInteractions(userService);
    }

    @Test
    void successfulRegistrationRedirectsToLogin() throws Exception {
        mockMvc.perform(post("/register").with(csrf())
                        .param("username", "denis")
                        .param("password", "secret123")
                        .param("confirmPassword", "secret123")
                        .param("fullName", "Денис")
                        .param("city", "MINSK"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?registered"));

        verify(userService).register(any());
    }
}