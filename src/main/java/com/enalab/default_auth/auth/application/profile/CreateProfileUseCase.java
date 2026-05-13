package com.enalab.default_auth.auth.application.profile;

import com.enalab.default_auth.auth.application.profile.input.CreateProfileInput;
import com.enalab.default_auth.auth.application.profile.output.ProfileOutput;
import com.enalab.default_auth.auth.domain.Profile;
import com.enalab.default_auth.auth.domain.ProfileId;
import com.enalab.default_auth.auth.domain.ProfileRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class CreateProfileUseCase {
    private final ProfileRepository profileRepository;

    @Transactional
    public ProfileOutput execute(CreateProfileInput input){
        return ProfileOutput.from(
                profileRepository.save(
                        Profile.builder()
                                .profileId(ProfileId.generate())
                                .name(input.name())
                                .build()));
    }
}
