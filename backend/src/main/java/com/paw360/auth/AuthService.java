package com.paw360.auth;

import com.paw360.common.NotFoundException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/** Creates accounts, and finds users for Spring Security when they sign in. */
@Service
public class AuthService implements UserDetailsService {

    private static final int BCRYPT_MAX_BYTES = 72;

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository users, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    public UserResponse register(RegisterRequest request) {
        AppUser user = new AppUser(
                request.name().trim(),
                cleanEmail(request.email()),
                hashPassword(request.password()));
        try {
            users.saveAndFlush(user);
        } catch (DataIntegrityViolationException e) {
            // The database allows each email only once.
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already registered");
        }
        return UserResponse.from(user);
    }

    public UserResponse findUser(Long id) {
        return users.findById(id).map(UserResponse::from)
                .orElseThrow(() -> new NotFoundException("User not found"));
    }

    String hashPassword(String password) {
        // Some characters, such as Hindi letters, use more than one byte.
        if (password.getBytes(StandardCharsets.UTF_8).length > BCRYPT_MAX_BYTES) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password is too long");
        }
        return passwordEncoder.encode(password);
    }

    @Override
    public UserDetails loadUserByUsername(String email) {
        return users.findByEmail(cleanEmail(email))
                .map(LoggedInUser::new)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }

    static String cleanEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
