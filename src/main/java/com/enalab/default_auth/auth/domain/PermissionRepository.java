package com.enalab.default_auth.auth.domain;

import java.util.List;

public interface PermissionRepository {
    Permission save(Permission permission);

    Permission findByName(String name);

    Permission findById(PermissionId permissionId);

    List<Permission> findAll();

    boolean existsById(PermissionId permissionId);

    void deleteById(PermissionId permissionId);
}
