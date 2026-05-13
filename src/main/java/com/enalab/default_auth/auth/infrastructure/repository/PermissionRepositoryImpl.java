package com.enalab.default_auth.auth.infrastructure.repository;

import com.enalab.default_auth.auth.domain.Permission;
import com.enalab.default_auth.auth.domain.PermissionId;
import com.enalab.default_auth.auth.domain.PermissionRepository;
import com.enalab.default_auth.auth.infrastructure.exception.PermissionByIdNotFoundException;
import com.enalab.default_auth.auth.infrastructure.exception.PermissionByNameNotFoundException;
import com.enalab.default_auth.auth.infrastructure.persistence.PermissionEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

@RequiredArgsConstructor
@Repository
public class PermissionRepositoryImpl implements PermissionRepository {

    private final PermissionCrudRepository permissionCrudRepository;

    @Override
    public Permission save(Permission permission) {
        var permissionEntity = PermissionEntity.from(permission);
        var saved = permissionCrudRepository.save(permissionEntity);
        return saved.toDomain();
    }

    @Override
    public Permission findById(PermissionId permissionId) {
        return permissionCrudRepository.findById(permissionId.id())
                .map(PermissionEntity::toDomain)
                .orElseThrow(() -> new PermissionByIdNotFoundException(permissionId.id().toString()));
    }

    @Override
    public Permission findByName(String name) {
        return permissionCrudRepository.findByName(name)
                .map(PermissionEntity::toDomain)
                .orElseThrow(() -> new PermissionByNameNotFoundException(name));
    }

    @Override
    public List<Permission> findAll() {
        return permissionCrudRepository.findAll().stream()
                .map(PermissionEntity::toDomain).toList();
    }

    @Override
    public boolean existsById(PermissionId permissionId) {
        return permissionCrudRepository.existsById(permissionId.id());
    }

    @Override
    public void deleteById(PermissionId permissionId) {
        permissionCrudRepository.deleteById(permissionId.id());
    }


}
