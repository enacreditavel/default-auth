package com.enalab.default_auth.auth.application.permission;

import com.enalab.default_auth.auth.domain.PermissionId;
import com.enalab.default_auth.auth.domain.PermissionRepository;
import com.enalab.default_auth.auth.infrastructure.exception.PermissionByIdNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
@Transactional
public class DeletePermissionUseCase {
    private final PermissionRepository permissionRepository;

    public void execute(String permissionId){
        if (!permissionRepository.existsById(PermissionId.generate(permissionId))){
            throw new PermissionByIdNotFoundException(permissionId);
        }
        permissionRepository.deleteById(PermissionId.generate(permissionId));
    }
}
