package com.aconids.cvtheque.iam.web;
import com.aconids.cvtheque.iam.dto.RoleDto;
import com.aconids.cvtheque.iam.services.interfaces.IAuthorizationManagerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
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


}
