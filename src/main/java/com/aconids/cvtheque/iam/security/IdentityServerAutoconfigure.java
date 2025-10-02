package com.aconids.cvtheque.iam.security;
import com.aconids.cvtheque.config.SsoProperties;
import com.aconids.cvtheque.iam.properties.SecurityManifestProperties;
import com.aconids.cvtheque.iam.services.interfaces.IIdentityApplicationManagementService;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;
@Service
public class IdentityServerAutoconfigure {
    private final SecurityManifestProperties manifest;
    private final SsoProperties properties;
    private final PermissionParser parser;

    private final RestTemplate restTemplate;
    private final IIdentityApplicationManagementService identityApplicationManagementService;
    private final Logger logger = Logger.getLogger(IdentityServerAutoconfigure.class.getSimpleName());

    public IdentityServerAutoconfigure(SecurityManifestProperties manifest, SsoProperties properties, PermissionParser parser, RestTemplate restTemplate, IIdentityApplicationManagementService identityApplicationManagementService) {
        this.manifest = manifest;
        this.properties = properties;
        this.parser = new PermissionParser(manifest);
        this.restTemplate = restTemplate;
        this.identityApplicationManagementService = identityApplicationManagementService;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void onReady() {

        if (manifest.isSynchronize()) {
            try {
                logger.log(Level.INFO, "Syncing permissions with IAM.");
                syncPermissions();
            } catch (Exception e) {
                logger.log(Level.INFO, e.getMessage());
            }
        }
    }

    /** Idempotent-ish: construit la liste depuis le manifest */
    public void syncPermissions() {
        Set<String> permissions = new LinkedHashSet<>();
        SortedSet<String> keys = new TreeSet<>(manifest.getPermissions().keySet());
        for (String key : keys) {
            String path = manifest.getPermissions().get(key).getPath();
            if (parser.isPermissionCode(key)) {
                if (path.contains("/")) {
                    String[] splits = path.split("/");
                    permissions.add(path.replace(splits[splits.length - 1], key + " " + splits[splits.length - 1]));
                } else {
                    permissions.add(key + " " + path);
                }
            }
        }
        identityApplicationManagementService.updateRemoteApplicationPermissions(
                properties.getApplicationRole(),
                new ArrayList<>(permissions)
        );
        logger.log(Level.INFO, "Successfully synced permissions with IAM");
    }
}
