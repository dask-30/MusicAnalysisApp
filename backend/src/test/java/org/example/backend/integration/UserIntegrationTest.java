package org.example.backend.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpHeaders;

class UserIntegrationTest extends IntegrationTest {

    static String profile(String name, String email) {
        return """
                {"username":"%s","email":"%s"}""".formatted(name, email);
    }

    static String passwords(String oldOne, String newOne) {
        return """
                {"oldPassword":"%s","newPassword":"%s"}""".formatted(oldOne, newOne);
    }

    @Test
    void userReadsOwnAccountAndAdminReadsAny() throws Exception {
        Account ana = user("ana");
        mvc.perform(as(ana, get("/api/users/{id}", ana.id())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("ana@test.com"));
        mvc.perform(as(admin(), get("/api/users/{id}", ana.id()))).andExpect(status().isOk());
    }

    @Test
    void anotherUsersAccountIsForbidden() throws Exception {
        Account ana = user("ana");
        Account bob = user("bob");
        mvc.perform(as(bob, get("/api/users/{id}", ana.id()))).andExpect(status().isForbidden());
        mvc.perform(as(bob, delete("/api/users/{id}", ana.id()))).andExpect(status().isForbidden());
        mvc.perform(as(bob, json(patch("/api/users/{id}", ana.id()), profile("x", "x@test.com"))))
                .andExpect(status().isForbidden());
        mvc.perform(as(bob, json(patch("/api/users/{id}/password", ana.id()), passwords(PASSWORD, "N3wPass!"))))
                .andExpect(status().isForbidden());
        assertThat(users.existsById(ana.id())).isTrue();
    }

    @Test
    void missingOrBrokenTokenIsUnauthorized() throws Exception {
        mvc.perform(get("/api/users/1")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/users/1").header(HttpHeaders.AUTHORIZATION, "Bearer nonsense"))
                .andExpect(status().isUnauthorized());
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-5", "abc"})
    void invalidIdsAreRejected(String id) throws Exception {
        mvc.perform(as(admin(), get("/api/users/{id}", id))).andExpect(status().isBadRequest());
        mvc.perform(as(user("ana"), delete("/api/users/{id}", id))).andExpect(status().isBadRequest());
    }

    @Test
    void unknownUserIsNotFoundForAdmin() throws Exception {
        mvc.perform(as(admin(), get("/api/users/999999"))).andExpect(status().isNotFound());
    }

    @Test
    void changingEmailKeepsTheTokenValid() throws Exception {
        Account ana = user("ana");
        mvc.perform(as(ana, json(patch("/api/users/{id}", ana.id()), profile("anna", "anna@test.com"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("anna"));
        mvc.perform(as(ana, get("/api/users/{id}", ana.id()))).andExpect(status().isOk());
    }

    @Test
    void profileUpdateRejectsBadOrTakenValues() throws Exception {
        Account ana = user("ana");
        user("bob");
        for (String body : new String[] {
            profile("", "ana@test.com"), profile("ana", "bad"),
            profile("bob", "ana@test.com"), profile("ana", "bob@test.com")
        }) {
            mvc.perform(as(ana, json(patch("/api/users/{id}", ana.id()), body))).andExpect(status().isBadRequest());
        }
    }

    @Test
    void passwordChangeReplacesTheOldPassword() throws Exception {
        Account ana = user("ana");
        mvc.perform(as(ana, json(patch("/api/users/{id}/password", ana.id()), passwords(PASSWORD, "N3wPass!"))))
                .andExpect(status().isNoContent());
        mvc.perform(json(post("/api/auth/login"), credentials("ana", PASSWORD))).andExpect(status().isUnauthorized());
        mvc.perform(json(post("/api/auth/login"), credentials("ana", "N3wPass!")))
                .andExpect(status().isOk());
    }

    @Test
    void passwordChangeRejectsBadInput() throws Exception {
        Account ana = user("ana");
        for (String body : new String[] {
            passwords("Wrong0ne!", "N3wPass!"), passwords(PASSWORD, "weak"),
            passwords("", "N3wPass!"), passwords(PASSWORD, "A1!" + "a".repeat(80))
        }) {
            mvc.perform(as(ana, json(patch("/api/users/{id}/password", ana.id()), body)))
                    .andExpect(status().isBadRequest());
        }
    }

    @Test
    void deletingAnAccountRemovesItsScoresAndDisablesTheToken() throws Exception {
        Account ana = user("ana");
        mvc.perform(as(
                        ana,
                        multipart("/api/scores")
                                .file(file("file", "a.musicxml", MUSIC_XML))
                                .param("title", "T")
                                .param("composer", "C")
                                .param("ownerId", "" + ana.id())))
                .andExpect(status().isCreated());
        mvc.perform(as(ana, delete("/api/users/{id}", ana.id()))).andExpect(status().isNoContent());
        assertThat(scores.count()).isZero();
        mvc.perform(as(ana, get("/api/users/{id}", ana.id()))).andExpect(status().isUnauthorized());
    }
}
