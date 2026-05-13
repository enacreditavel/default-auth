package com.enalab.default_auth.auth.application.profile.output;

import com.enalab.default_auth.auth.domain.Profile;

import java.util.UUID;

public record ProfileOutput(UUID id, String name) {
    public static ProfileOutput from(Profile profile) {
        return new ProfileOutput(profile.getProfileId().id(), profile.getName());
    }
}
