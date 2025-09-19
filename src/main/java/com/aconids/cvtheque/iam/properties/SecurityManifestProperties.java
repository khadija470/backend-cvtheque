package com.aconids.cvtheque.iam.properties;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Map;
@ConfigurationProperties(prefix = "application.security.manifest")
public class SecurityManifestProperties {

    // "permission-prefix-identifier: CVT"
    private String permissionPrefixIdentifier;

    // correspond à "permissions: { CVT-01: {path:..., name:...}, ... }"
    private Map<String, SecurityManifestPermission> permissions;

    private boolean synchronize;
    private boolean repairGroups;

    public String getPermissionPrefixIdentifier() { return permissionPrefixIdentifier; }
    public void setPermissionPrefixIdentifier(String permissionPrefixIdentifier) {
        this.permissionPrefixIdentifier = permissionPrefixIdentifier;
    }

    public Map<String, SecurityManifestPermission> getPermissions() { return permissions; }
    public void setPermissions(Map<String, SecurityManifestPermission> permissions) {
        this.permissions = permissions;
    }

    public boolean isSynchronize() { return synchronize; }
    public void setSynchronize(boolean synchronize) { this.synchronize = synchronize; }

    public boolean isRepairGroups() { return repairGroups; }
    public void setRepairGroups(boolean repairGroups) { this.repairGroups = repairGroups; }
}

