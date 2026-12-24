package com.paw360.notification;

import jakarta.validation.constraints.NotNull;

public record ReminderSettings(@NotNull Boolean emailReminders) {
}
