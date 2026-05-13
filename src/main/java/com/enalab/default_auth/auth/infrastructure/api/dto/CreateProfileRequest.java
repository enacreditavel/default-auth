package com.enalab.default_auth.auth.infrastructure.api.dto;

import com.enalab.default_auth.auth.application.profile.input.CreateProfileInput;

public record CreateProfileRequest(String name) {
    public CreateProfileInput toInput(){
        return new CreateProfileInput(name);
    }
}
