package org.example.backend.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.http.MediaType;

class AuthIntegrationTest extends IntegrationTest {

    @Test
    void registerCreatesAPlainUserWithoutExposingThePassword() throws Exception {
        mvc.perform(json(post("/api/auth/register"), registration("ana", "ana@test.com", PASSWORD)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("ana"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
        assertThat(users.findByUsername("ana").orElseThrow().getUserRole().name())
                .isEqualTo("USER");
    }

    @Test
    void registerIgnoresARequestedRole() throws Exception {
        mvc.perform(json(post("/api/auth/register"), """
                {"username":"eve","email":"eve@test.com","password":"Passw0rd!","userRole":"ADMIN"}"""));
        users.findByUsername("eve")
                .ifPresent(u -> assertThat(u.getUserRole().name()).isEqualTo("USER"));
    }

    @ParameterizedTest
    @CsvSource({
        "'', a@test.com, Passw0rd!",
        "bob, '', Passw0rd!",
        "bob, not-an-email, Passw0rd!",
        "bob, a@test.com, ''",
        "bob, a@test.com, passw0rd!",
        "bob, a@test.com, Password!",
        "bob, a@test.com, Passw0rdd"
    })
    void registerRejectsInvalidInput(String name, String email, String password) throws Exception {
        mvc.perform(json(post("/api/auth/register"), registration(name, email, password)))
                .andExpect(status().isBadRequest());
        assertThat(users.count()).isZero();
    }

    @ParameterizedTest
    @CsvSource({"ana, other@test.com", "other, ana@test.com"})
    void registerRejectsDuplicates(String name, String email) throws Exception {
        user("ana");
        mvc.perform(json(post("/api/auth/register"), registration(name, email, PASSWORD)))
                .andExpect(status().isBadRequest());
    }

    @ParameterizedTest
    @CsvSource({"ana", "ana@test.com"})
    void loginWorksWithUsernameOrEmail(String identifier) throws Exception {
        user("ana");
        mvc.perform(json(post("/api/auth/login"), credentials(identifier, PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @ParameterizedTest
    @CsvSource({"ana, Wrong0ne!", "nobody, Passw0rd!"})
    void loginRejectsBadCredentials(String identifier, String password) throws Exception {
        user("ana");
        mvc.perform(json(post("/api/auth/login"), credentials(identifier, password)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void malformedRequestsAreRejected() throws Exception {
        mvc.perform(json(post("/api/auth/login"), "{oops")).andExpect(status().isBadRequest());
        mvc.perform(json(post("/api/auth/login"), credentials("", ""))).andExpect(status().isBadRequest());
        mvc.perform(post("/api/auth/login").contentType(MediaType.TEXT_PLAIN).content("x"))
                .andExpect(status().isUnsupportedMediaType());
    }
}
