package com.paw360.auth;

/** What we tell the website about a user. The password is never included. */
public record UserResponse(String name, String email, boolean emailVerified) {

    static UserResponse from(AppUser user) {
        return new UserResponse(user.getName(), user.getEmail(), user.isEmailVerified());
    }
}
