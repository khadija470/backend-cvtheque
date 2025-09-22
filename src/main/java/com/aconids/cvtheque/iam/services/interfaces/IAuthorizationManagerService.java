package com.aconids.cvtheque.iam.services.interfaces;
import com.aconids.cvtheque.iam.dto.RoleDto;

import java.util.List;
import java.util.Map;

public interface IAuthorizationManagerService {
    void createRole(RoleDto roleDto);
    boolean roleExists(String roleDisplay);
    void deleteGroupById(String groupId);
    void updateRole(String roleName, String newName);
    void deleteRole(String roleName);
    List<String> getAllRoles();

    void assignPermissionsRole(String roleDisplayName, List<String> codes);

    List<String> searchRoles(String keyword);

    void fetchRolePermissions(Map<String, Object> buffer, String groupDisplayName, List<String> codeMemory);

    Map<String, Object> getTreeRolePermissions(String roleDisplayName);

}
