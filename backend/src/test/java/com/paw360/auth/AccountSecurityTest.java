package com.paw360.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.persistence.EntityManager;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mail.MailSender;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.RequestBuilder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Uses your local database. @Transactional removes the test data after each test. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AccountSecurityTest {

    private static final String PRIYA = "priya@test.example";
    private static final String OLD = "old-password";
    private static final String NEW = "new-password";

    private final List<SimpleMailMessage> sent = new ArrayList<>();

    @Autowired
    private MockMvc mvc;
    @Autowired
    private UserRepository users;
    @Autowired
    private EmailTokenRepository tokens;
    @Autowired
    private AuthService authService;
    @Autowired
    private LoginAttempts loginAttempts;
    @Autowired
    private SessionRegistry sessions;
    @Autowired
    private EntityManager entityManager;

    private AccountService accounts;

    @BeforeEach
    void setUp() {
        MailSender fakeMail = emails -> sent.addAll(List.of(emails));
        accounts = new AccountService(users, tokens, authService, loginAttempts, sessions, fakeMail,
                "paw360@test.example", "http://localhost:3000");
        authService.register(new RegisterRequest("Priya", PRIYA, OLD));
        loginAttempts.clear(PRIYA);
    }

    @Test
    void resetChangesThePasswordAndSignsOutOldSessions() throws Exception {
        MockHttpSession oldSession = (MockHttpSession) mvc.perform(login(OLD))
                .andExpect(status().isNoContent()).andReturn().getRequest().getSession(false);
        mvc.perform(get("/api/pets").session(oldSession)).andExpect(status().isOk());

        accounts.sendResetLink(" PRIYA@test.example ");
        accounts.resetPassword(tokenFromEmail(), NEW);
        entityManager.flush();

        mvc.perform(get("/api/pets").session(oldSession)).andExpect(status().isUnauthorized());
        mvc.perform(login(OLD)).andExpect(status().isUnauthorized());
        mvc.perform(login(NEW)).andExpect(status().isNoContent());
        assertTrue(users.findByEmail(PRIYA).orElseThrow().isEmailVerified());
    }

    @Test
    void linksWorkOnlyOnceAndOnlyForTheirPurpose() {
        accounts.sendResetLink(PRIYA);
        String token = tokenFromEmail();

        assertThrows(ResponseStatusException.class, () -> accounts.verifyEmail(token));
        accounts.resetPassword(token, NEW);
        assertThrows(ResponseStatusException.class, () -> accounts.resetPassword(token, OLD));
    }

    @Test
    void oldLinksDoNotWork() {
        Long id = users.findByEmail(PRIYA).orElseThrow().getId();
        Instant longAgo = Instant.now().minus(Duration.ofMinutes(31));
        tokens.saveAndFlush(new EmailToken(id, TokenPurpose.RESET_PASSWORD, AccountService.hash("secret"), longAgo));

        assertThrows(ResponseStatusException.class, () -> accounts.resetPassword("secret", NEW));
    }

    @Test
    void emailsAreNotSentToStrangersOrTooOften() {
        accounts.sendResetLink("nobody@test.example");
        assertEquals(0, sent.size());

        accounts.sendResetLink(PRIYA);
        accounts.sendResetLink(PRIYA);
        assertEquals(1, sent.size());
    }

    @Test
    void theAnswerIsTheSameWithAndWithoutAnAccount() throws Exception {
        for (String email : List.of(PRIYA, "nobody@test.example")) {
            mvc.perform(post("/api/auth/forgot-password").with(csrf())
                            .contentType(MediaType.APPLICATION_JSON).content("{\"email\":\"" + email + "\"}"))
                    .andExpect(status().isNoContent());
        }
    }

    @Test
    void verifyingConfirmsTheEmail() {
        assertFalse(users.findByEmail(PRIYA).orElseThrow().isEmailVerified());
        accounts.sendVerificationLink(PRIYA);
        accounts.verifyEmail(tokenFromEmail());
        assertTrue(users.findByEmail(PRIYA).orElseThrow().isEmailVerified());
    }

    @Test
    void tooManyWrongPasswordsBlockLogin() throws Exception {
        for (int i = 0; i < LoginAttempts.MAX_MISTAKES; i++) {
            mvc.perform(login("wrong-password")).andExpect(status().isUnauthorized());
        }
        mvc.perform(login(OLD)).andExpect(status().isTooManyRequests());

        accounts.sendResetLink(PRIYA);
        accounts.resetPassword(tokenFromEmail(), NEW);
        entityManager.flush();
        mvc.perform(login(NEW)).andExpect(status().isNoContent());
    }

    private static RequestBuilder login(String password) {
        return post("/api/auth/login").with(csrf()).param("email", PRIYA).param("password", password);
    }

    private String tokenFromEmail() {
        String text = sent.getLast().getText();
        return text.substring(text.indexOf('#') + 1).split("\\s")[0];
    }
}
