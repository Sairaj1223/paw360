package com.paw360.auth;

import java.util.List;
import org.springframework.security.core.userdetails.User;

/** The signed-in user that Spring Security remembers in the session. */
public class LoggedInUser extends User {

    private final Long id;
    private final String name;

    public LoggedInUser(AppUser user) {
        super(user.getEmail(), user.getPasswordHash(), List.of());
        this.id = user.getId();
        this.name = user.getName();
    }

    public Long getId() { return id; }
    public String getName() { return name; }
}
