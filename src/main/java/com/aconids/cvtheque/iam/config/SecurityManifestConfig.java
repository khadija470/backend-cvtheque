package com.aconids.cvtheque.iam.config;

import com.aconids.cvtheque.iam.properties.SecurityManifestProperties;
import com.aconids.cvtheque.iam.security.PermissionParser;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SecurityManifestConfig {
    @Bean
    public PermissionParser permissionParser(SecurityManifestProperties props) {
        return new PermissionParser(props);
    }
}
