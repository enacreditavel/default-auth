package com.enalab.default_auth.auth.infrastructure.repository;

import com.enalab.default_auth.auth.infrastructure.persistence.ProfileEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ProfileCrudRepository extends JpaRepository<ProfileEntity, UUID> {

    Optional<ProfileEntity> findByName(String name);
}
