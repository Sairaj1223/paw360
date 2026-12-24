package com.paw360.auth;

/** What we tell the website about a user. The password is never included. */
public record UserResponse(String name, String email) {
}
