package com.paw360.auth;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.mail.MailSender;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.security.core.session.SessionInformation;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Confirms emails and resets passwords, using secret links that work only once. */
@Service
public class AccountService {

    /** Stops someone from filling another person's inbox. */
    private static final Duration WAIT_BETWEEN_EMAILS = Duration.ofMinutes(1);

    private static final Logger log = LoggerFactory.getLogger(AccountService.class);

    private final UserRepository users;
    private final EmailTokenRepository tokens;
    private final AuthService authService;
    private final LoginAttempts loginAttempts;
    private final SessionRegistry sessions;
    private final MailSender mailSender;
    private final String from;
    private final String websiteUrl;
    private final SecureRandom random = new SecureRandom();

    public AccountService(UserRepository users, EmailTokenRepository tokens, AuthService authService,
            LoginAttempts loginAttempts, SessionRegistry sessions, MailSender mailSender,
            @Value("${spring.mail.username}") String from,
            @Value("${paw360.website-url}") String websiteUrl) {
        this.users = users;
        this.tokens = tokens;
        this.authService = authService;
        this.loginAttempts = loginAttempts;
        this.sessions = sessions;
        this.mailSender = mailSender;
        this.from = from;
        this.websiteUrl = websiteUrl;
    }

    /** Does nothing if the email has no account. The website shows the same message either way. */
    public void sendResetLink(String email) {
        users.findByEmail(AuthService.cleanEmail(email)).ifPresent(user -> sendLink(user,
                TokenPurpose.RESET_PASSWORD, "/reset-password", "Paw360: reset your password", """
                Hi %s,

                Open this link to choose a new password. It works once, for 30 minutes:

                %s

                If you didn't ask for this, you can ignore this email. Your password stays the same.
                """));
    }

    public void sendVerificationLink(String email) {
        users.findByEmail(email).filter(user -> !user.isEmailVerified()).ifPresent(user -> sendLink(user,
                TokenPurpose.VERIFY_EMAIL, "/verify-email", "Paw360: confirm your email", """
                Hi %s,

                Open this link to confirm your email for Paw360. It works for 2 days:

                %s

                If you didn't create this account, you can ignore this email.
                """));
    }

    /** Having the link proves that this person can read the inbox, so the email is confirmed too. */
    @Transactional
    public void resetPassword(String token, String newPassword) {
        String passwordHash = authService.hashPassword(newPassword);
        AppUser user = useToken(token, TokenPurpose.RESET_PASSWORD);
        user.setPasswordHash(passwordHash);
        user.setEmailVerified(true);
        loginAttempts.clear(user.getEmail());
        signOutEverywhere(user);
    }

    @Transactional
    public void verifyEmail(String token) {
        useToken(token, TokenPurpose.VERIFY_EMAIL).setEmailVerified(true);
    }

    private void sendLink(AppUser user, TokenPurpose purpose, String page, String subject, String text) {
        if (from.isBlank()) {
            log.info("No account email sent, because MAIL_USERNAME is not set");
            return;
        }
        Instant now = Instant.now();
        if (tokens.existsByUserIdAndPurposeAndCreatedAtAfter(user.getId(), purpose, now.minus(WAIT_BETWEEN_EMAILS))) {
            return;
        }
        byte[] secret = new byte[32];
        random.nextBytes(secret);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(secret);

        tokens.deleteOld(user.getId(), purpose);
        tokens.save(new EmailToken(user.getId(), purpose, hash(token), now));

        // The part after # stays in the browser, so the secret never reaches server logs.
        String link = websiteUrl + page + "#" + token;
        SimpleMailMessage email = new SimpleMailMessage();
        email.setFrom(from);
        email.setTo(user.getEmail());
        email.setSubject(subject);
        email.setText(text.formatted(user.getName(), link));
        try {
            mailSender.send(email);
        } catch (MailException e) {
            tokens.deleteByHash(hash(token)); // Lets the user try again immediately.
            log.warn("Could not send an account email: {}", e.getMessage());
        }
    }

    private AppUser useToken(String token, TokenPurpose purpose) {
        EmailToken found = tokens.findByTokenHashAndPurpose(hash(token), purpose)
                .filter(t -> t.getExpiresAt().isAfter(Instant.now()))
                .orElseThrow(AccountService::badLink);
        if (tokens.deleteByHash(hash(token)) != 1) throw badLink();
        return users.findById(found.getUserId()).orElseThrow(AccountService::badLink);
    }

    /** If someone else knew the old password, they are signed out as well. */
    private void signOutEverywhere(AppUser user) {
        sessions.getAllSessions(new LoggedInUser(user), false).forEach(SessionInformation::expireNow);
    }

    private static ResponseStatusException badLink() {
        return new ResponseStatusException(HttpStatus.GONE, "This link is not valid any more");
    }

    static String hash(String token) {
        try {
            MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(sha256.digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e); // Every Java version has SHA-256.
        }
    }
}
