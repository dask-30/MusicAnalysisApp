package org.example.backend.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.jayway.jsonpath.JsonPath;
import org.example.backend.omr.OmrClient;
import org.example.backend.score.ScoreRepository;
import org.example.backend.user.UserRepository;
import org.example.backend.user.model.User;
import org.example.backend.user.model.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.AbstractMockHttpServletRequestBuilder;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest(
        properties = {
            "jwt.secret=integrationTestSecretThatIsLongEnough0000000000000000000000000000",
            "jwt.expiration-ms=3600000",
            "spring.jpa.show-sql=false"
        })
@AutoConfigureMockMvc
@Import(IntegrationTest.Containers.class)
abstract class IntegrationTest {

    @TestConfiguration(proxyBeanMethods = false)
    static class Containers {
        @Bean
        @ServiceConnection
        PostgreSQLContainer postgres() {
            return new PostgreSQLContainer("postgres:17-alpine");
        }
    }

    static final String PASSWORD = "Passw0rd!";
    static final String MUSIC_XML = """
            <?xml version="1.0" encoding="UTF-8"?>
            <score-partwise version="3.1">
              <part-list><score-part id="P1"><part-name>Piano</part-name></score-part></part-list>
              <part id="P1"><measure number="1">
                <attributes><divisions>1</divisions><clef><sign>G</sign><line>2</line></clef></attributes>
                <note><pitch><step>C</step><octave>4</octave></pitch><duration>4</duration><type>whole</type></note>
              </measure></part>
            </score-partwise>
            """;

    @Autowired
    MockMvc mvc;

    @Autowired
    UserRepository users;

    @Autowired
    ScoreRepository scores;

    @Autowired
    PasswordEncoder encoder;

    @MockitoBean
    OmrClient omr;

    record Account(long id, String token) {}

    @BeforeEach
    void cleanDatabase() {
        users.deleteAll(); // scores go too, through ON DELETE CASCADE
    }

    static String registration(String name, String email, String password) {
        return """
                {"username":"%s","email":"%s","password":"%s"}""".formatted(name, email, password);
    }

    static String credentials(String identifier, String password) {
        return """
                {"identifier":"%s","password":"%s"}""".formatted(identifier, password);
    }

    static <T extends AbstractMockHttpServletRequestBuilder<T>> T as(Account account, T request) {
        return request.header(HttpHeaders.AUTHORIZATION, "Bearer " + account.token());
    }

    static <T extends AbstractMockHttpServletRequestBuilder<T>> T json(T request, String body) {
        return request.contentType(MediaType.APPLICATION_JSON).content(body);
    }

    static MockMultipartFile file(String param, String name, String content) {
        return new MockMultipartFile(param, name, "application/octet-stream", content.getBytes());
    }

    static long id(String body) {
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    Account user(String name) throws Exception {
        mvc.perform(json(post("/api/auth/register"), registration(name, name + "@test.com", PASSWORD)));
        return login(name);
    }

    Account admin() throws Exception {
        users.save(new User(null, "admin", encoder.encode(PASSWORD), "admin@test.com", UserRole.ADMIN, null));
        return login("admin");
    }

    private Account login(String name) throws Exception {
        String body = mvc.perform(json(post("/api/auth/login"), credentials(name, PASSWORD)))
                .andReturn()
                .getResponse()
                .getContentAsString();
        long userId = ((Number) JsonPath.read(body, "$.userId")).longValue();
        return new Account(userId, JsonPath.read(body, "$.token"));
    }
}
