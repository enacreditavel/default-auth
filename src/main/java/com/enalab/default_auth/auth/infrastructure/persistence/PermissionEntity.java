package com.enalab.default_auth.auth.infrastructure.persistence;

import com.enalab.default_auth.auth.domain.Permission;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Table(name = "permissions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PermissionEntity {
    @Id
    private UUID permissionEntityId;

    @Column(unique = true, nullable = false)
    private String name;

    public static PermissionEntity from(Permission permission){
        return PermissionEntity.builder()
                .permissionEntityId(permission.permissionId().id())
                .name(permission.name())
                .build();
    }

    public Permission toDomain(){
        return Permission.create(this.permissionEntityId, this.name);
    }
}
