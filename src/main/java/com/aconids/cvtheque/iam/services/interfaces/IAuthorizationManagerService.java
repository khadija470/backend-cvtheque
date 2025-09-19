package com.aconids.cvtheque.iam.services.interfaces;
import com.aconids.cvtheque.iam.dto.RoleDto;
public interface IAuthorizationManagerService {
    void createRole(RoleDto roleDto);
    boolean roleExists(String roleDisplay);
    void deleteGroupById(String groupId);
    void updateRole(String roleName, String newName);
    void deleteRole(String roleName);

}
