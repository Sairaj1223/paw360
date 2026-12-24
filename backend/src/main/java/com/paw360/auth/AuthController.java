package com.paw360.auth;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.task.TaskExecutor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Everything about accounts. Spring Security handles login and logout: see SecurityConfig. */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService service;
    private final AccountService accounts;
    private final TaskExecutor background;

    public AuthController(AuthService service, AccountService accounts,
            @Qualifier("applicationTaskExecutor") TaskExecutor background) {
        this.service = service;
        this.accounts = accounts;
        this.background = background;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request) {
        UserResponse user = service.register(request);
        background.execute(() -> accounts.sendVerificationLink(user.email()));
        return user;
    }

    @GetMapping("/me")
    public UserResponse me(@AuthenticationPrincipal LoggedInUser user) {
        return service.findUser(user.getId());
    }

    @PostMapping("/send-verification")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void sendVerification(@AuthenticationPrincipal LoggedInUser user) {
        background.execute(() -> accounts.sendVerificationLink(user.getUsername()));
    }

    @PostMapping("/verify-email")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void verifyEmail(@Valid @RequestBody VerifyEmailRequest request) {
        accounts.verifyEmail(request.token());
    }

    /**
     * Always gives the same answer. The email is sent in the background, so even the
     * response time does not show whether the account exists.
     */
    @PostMapping("/forgot-password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        background.execute(() -> accounts.sendResetLink(request.email()));
    }

    @PostMapping("/reset-password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        accounts.resetPassword(request.token(), request.password());
    }
}
