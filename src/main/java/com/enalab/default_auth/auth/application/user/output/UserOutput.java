package com.enalab.default_auth.auth.application.user.output;

import com.enalab.default_auth.auth.domain.User;

import java.time.Instant;
import java.util.UUID;

public record UserOutput(UUID id, String username, String email, Instant createdAt) {
    public static UserOutput from(User user) {
        return new UserOutput(user.getUserId().id(), user.getUsername(), user.getEmail(), user.getCreatedAt());

    }
}
