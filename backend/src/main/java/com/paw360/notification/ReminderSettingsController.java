package com.paw360.notification;

import com.paw360.auth.AppUser;
import com.paw360.auth.LoggedInUser;
import com.paw360.auth.UserRepository;
import com.paw360.common.NotFoundException;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Lets users turn reminder emails on and off. */
@RestController
@RequestMapping("/api/reminder-settings")
public class ReminderSettingsController {

    private final UserRepository users;

    public ReminderSettingsController(UserRepository users) {
        this.users = users;
    }

    @GetMapping
    public ReminderSettings get(@AuthenticationPrincipal LoggedInUser user) {
        return new ReminderSettings(findUser(user).isEmailReminders());
    }

    @PutMapping
    public ReminderSettings update(@AuthenticationPrincipal LoggedInUser user,
            @Valid @RequestBody ReminderSettings settings) {
        AppUser appUser = findUser(user);
        appUser.setEmailReminders(settings.emailReminders());
        users.save(appUser);
        return settings;
    }

    private AppUser findUser(LoggedInUser user) {
        return users.findById(user.getId()).orElseThrow(() -> new NotFoundException("User not found"));
    }
}
