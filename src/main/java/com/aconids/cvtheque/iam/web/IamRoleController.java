package com.aconids.cvtheque.iam.web;
import com.aconids.cvtheque.iam.dto.RoleDto;
import com.aconids.cvtheque.iam.dto.RolePermissionsRequest;
import com.aconids.cvtheque.iam.services.interfaces.IAuthorizationManagerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
@RestController
@RequestMapping("/api/iam/role")
@RequiredArgsConstructor
public class IamRoleController {

    private final IAuthorizationManagerService authorizationManagerService;
    @PostMapping
    public ResponseEntity<Void> create(@RequestBody @Valid RoleDto dto) {
        authorizationManagerService.createRole(dto);
        return ResponseEntity.status(201).build();
    }

    @PutMapping("/{roleName}")
    public ResponseEntity<Void> rename(@PathVariable String roleName,
                                       @RequestParam("newName") String newName) {
        authorizationManagerService.updateRole(roleName, newName);
        return ResponseEntity.noContent().build(); // 204
    }

    @DeleteMapping("/{roleName}")
    public ResponseEntity<Void> delete(@PathVariable String roleName) {
        authorizationManagerService.deleteRole(roleName);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{roleDisplay}/permissions")
    public ResponseEntity<Map<String,Object>> getPermissions(@PathVariable String roleDisplay) {
        return ResponseEntity.ok(authorizationManagerService.getTreeRolePermissions(roleDisplay));
    }

    @PostMapping("/{roleDisplay}/permissions")
    public ResponseEntity<Void> authorizeRole(
            @PathVariable String roleDisplay,
            @Valid @RequestBody RolePermissionsRequest body
    ) {
        authorizationManagerService.assignPermissionsRole(roleDisplay, body.codes());
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<List<String>> listAll(@RequestParam(value = "keyword", required = false) String keyword) {
        if (keyword != null && !keyword.isBlank()) {
            return ResponseEntity.ok(authorizationManagerService.searchRoles(keyword));
        }
        return ResponseEntity.ok(authorizationManagerService.getAllRoles());
    }



}
