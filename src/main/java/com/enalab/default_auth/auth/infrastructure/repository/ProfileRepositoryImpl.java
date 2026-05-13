package com.enalab.default_auth.auth.infrastructure.repository;

import com.enalab.default_auth.auth.domain.Profile;
import com.enalab.default_auth.auth.domain.ProfileId;
import com.enalab.default_auth.auth.domain.ProfileRepository;
import com.enalab.default_auth.auth.infrastructure.exception.ProfileByIdNotFoundException;
import com.enalab.default_auth.auth.infrastructure.exception.ProfileByNameNotFoundException;
import com.enalab.default_auth.auth.infrastructure.persistence.ProfileEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

@RequiredArgsConstructor
@Repository
public class ProfileRepositoryImpl implements ProfileRepository {

    private final ProfileCrudRepository profileCrudRepository;

    @Override
    public Profile save(Profile profile) {
        var profileEntity = ProfileEntity.from(profile);
        var saved = profileCrudRepository.save(profileEntity);
        return saved.toDomain();
    }

    @Override
    public Profile findByName(String name) {
        return profileCrudRepository.findByName(name)
                .map(ProfileEntity::toDomain)
                .orElseThrow(() -> new ProfileByNameNotFoundException(name));
    }

    @Override
    public Profile findById(ProfileId profileId) {
        return profileCrudRepository.findById(profileId.id())
                .map(ProfileEntity::toDomain)
                .orElseThrow(() -> new ProfileByIdNotFoundException(profileId.toString()));
    }

    @Override
    public List<Profile> findAll() {
        return profileCrudRepository.findAll().stream().map(ProfileEntity::toDomain).toList();
    }

    @Override
    public void deleteById(ProfileId profileId) {
        profileCrudRepository.deleteById(profileId.id());
    }
}
