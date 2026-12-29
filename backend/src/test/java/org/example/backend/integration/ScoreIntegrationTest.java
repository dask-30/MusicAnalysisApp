package org.example.backend.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

class ScoreIntegrationTest extends IntegrationTest {

    private long upload(Account who) throws Exception {
        return id(mvc.perform(as(
                        who,
                        multipart("/api/scores")
                                .file(file("file", "a.musicxml", MUSIC_XML))
                                .param("title", "Prelude")
                                .param("composer", "Bach")
                                .param("ownerId", "" + who.id())))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString());
    }

    @Test
    void uploadListReadDownloadAndDelete() throws Exception {
        Account ana = user("ana");
        long score = upload(ana);
        mvc.perform(as(ana, get("/api/scores").param("ownerId", "" + ana.id())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Prelude"));
        mvc.perform(as(ana, get("/api/scores/{id}", score)))
                .andExpect(jsonPath("$.composer").value("Bach"));
        mvc.perform(as(ana, get("/api/scores/{id}/file", score)))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/vnd.recordare.musicxml"));
        mvc.perform(as(ana, delete("/api/scores/{id}", score))).andExpect(status().isNoContent());
        mvc.perform(as(ana, get("/api/scores/{id}", score))).andExpect(status().isNotFound());
    }

    @Test
    void updateWithoutAFileKeepsTheContent() throws Exception {
        Account ana = user("ana");
        long score = upload(ana);
        mvc.perform(as(
                        ana,
                        multipart(HttpMethod.PUT, "/api/scores/{id}", score)
                                .param("title", "Fugue")
                                .param("composer", "Bach")
                                .param("ownerId", "" + ana.id())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Fugue"));
        mvc.perform(as(ana, get("/api/scores/{id}/file", score))).andExpect(status().isOk());
    }

    @Test
    void ownerIsTakenFromTheTokenNotTheRequest() throws Exception {
        Account ana = user("ana");
        Account bob = user("bob");
        mvc.perform(as(
                        bob,
                        multipart("/api/scores")
                                .file(file("file", "a.musicxml", MUSIC_XML))
                                .param("title", "T")
                                .param("composer", "C")
                                .param("ownerId", "" + ana.id())))
                .andExpect(status().isCreated());
        mvc.perform(as(ana, get("/api/scores").param("ownerId", "" + ana.id())))
                .andExpect(jsonPath("$.content").isEmpty());
    }

    @Test
    void anotherUsersScoreIsForbidden() throws Exception {
        Account ana = user("ana");
        Account bob = user("bob");
        long score = upload(ana);
        mvc.perform(as(bob, get("/api/scores").param("ownerId", "" + ana.id()))).andExpect(status().isForbidden());
        mvc.perform(as(bob, get("/api/scores/{id}", score))).andExpect(status().isForbidden());
        mvc.perform(as(bob, get("/api/scores/{id}/file", score))).andExpect(status().isForbidden());
        mvc.perform(as(bob, delete("/api/scores/{id}", score))).andExpect(status().isForbidden());
        mvc.perform(as(
                        bob,
                        multipart(HttpMethod.PUT, "/api/scores/{id}", score)
                                .param("title", "x")
                                .param("ownerId", "" + bob.id())))
                .andExpect(status().isForbidden());
        mvc.perform(as(
                        bob,
                        multipart(HttpMethod.PUT, "/api/scores/{id}/photos", score)
                                .file(file("photos", "1.png", "img"))
                                .param("title", "x")
                                .param("composer", "x")
                                .param("ownerId", "" + bob.id())))
                .andExpect(status().isForbidden());
        verifyNoInteractions(omr); // no recognition for someone who isn't allowed
    }

    @Test
    void scoresNeedAToken() throws Exception {
        mvc.perform(get("/api/scores").param("ownerId", "1")).andExpect(status().isUnauthorized());
        mvc.perform(delete("/api/scores/1")).andExpect(status().isUnauthorized());
    }

    @ParameterizedTest
    @CsvSource({"-1, 10", "0, 0", "0, -3", "abc, 10", "0, abc"})
    void invalidPagingIsRejected(String page, String size) throws Exception {
        Account ana = user("ana");
        mvc.perform(as(
                        ana,
                        get("/api/scores")
                                .param("ownerId", "" + ana.id())
                                .param("pageNumber", page)
                                .param("pageSize", size)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void invalidOrUnknownIds() throws Exception {
        Account ana = user("ana");
        mvc.perform(as(ana, get("/api/scores"))).andExpect(status().isBadRequest());
        mvc.perform(as(ana, get("/api/scores/abc"))).andExpect(status().isBadRequest());
        for (long unknown : new long[] {-1, 0, 999999}) {
            mvc.perform(as(ana, get("/api/scores/{id}", unknown))).andExpect(status().isNotFound());
            mvc.perform(as(ana, delete("/api/scores/{id}", unknown))).andExpect(status().isNotFound());
        }
    }

    @ParameterizedTest
    @CsvSource({
        "notes.txt, just some text",
        "empty.musicxml, ''",
        "broken.musicxml, <score-partwise>",
        "page.xml, <html></html>",
        "fake.mxl, not a zip"
    })
    void unacceptedFilesAreRejected(String name, String content) throws Exception {
        Account ana = user("ana");
        mvc.perform(as(
                        ana,
                        multipart("/api/scores")
                                .file(file("file", name, content))
                                .param("title", "T")
                                .param("composer", "C")
                                .param("ownerId", "" + ana.id())))
                .andExpect(status().isBadRequest());
        assertThat(scores.count()).isZero();
    }

    @Test
    void uploadWithoutAFileIsRejected() throws Exception {
        Account ana = user("ana");
        mvc.perform(as(
                        ana,
                        multipart("/api/scores")
                                .param("title", "T")
                                .param("composer", "C")
                                .param("ownerId", "" + ana.id())))
                .andExpect(status().isBadRequest());
    }

    @Test
    void photosBecomeAScore() throws Exception {
        Account ana = user("ana");
        when(omr.recognize(any())).thenReturn(MUSIC_XML.getBytes());
        mvc.perform(as(
                        ana,
                        multipart("/api/scores/photos")
                                .file(file("photos", "1.png", "a"))
                                .file(file("photos", "2.png", "b"))
                                .param("title", "Scan")
                                .param("composer", "C")
                                .param("ownerId", "" + ana.id())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Scan"));
    }

    @ParameterizedTest
    @CsvSource({"422", "502"})
    void recognitionFailuresSaveNothing(int code) throws Exception {
        Account ana = user("ana");
        when(omr.recognize(any())).thenThrow(new ResponseStatusException(HttpStatus.valueOf(code), "failed"));
        mvc.perform(as(
                        ana,
                        multipart("/api/scores/photos")
                                .file(file("photos", "1.png", "a"))
                                .param("title", "T")
                                .param("composer", "C")
                                .param("ownerId", "" + ana.id())))
                .andExpect(status().is(code));
        assertThat(scores.count()).isZero();
    }

    @Test
    void photoUploadNeedsPhotos() throws Exception {
        Account ana = user("ana");
        mvc.perform(as(
                        ana,
                        multipart("/api/scores/photos")
                                .param("title", "T")
                                .param("composer", "C")
                                .param("ownerId", "" + ana.id())))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(omr);
    }
}
