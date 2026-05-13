package com.enalab.default_auth.auth.domain;

import java.util.List;

public interface ProfileRepository {
    Profile save(Profile profile);

    Profile findById(ProfileId profileId);

    Profile findByName(String name);

    List<Profile> findAll();

    void deleteById(ProfileId id);
}
