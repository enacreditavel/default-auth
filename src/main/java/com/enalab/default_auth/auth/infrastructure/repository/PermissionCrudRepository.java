package com.enalab.default_auth.auth.infrastructure.repository;

import com.enalab.default_auth.auth.infrastructure.persistence.PermissionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PermissionCrudRepository extends JpaRepository<PermissionEntity, UUID> {
    Optional<PermissionEntity> findByName(String name);
}
