package com.aconids.cvtheque.config;
import org.springframework.boot.context.properties.ConfigurationProperties;
import java.util.HashMap;
import java.util.Map;
@ConfigurationProperties(prefix = "application.security.sso")
public class SsoProperties {
    private String applicationUsername;
    private String applicationPassword;
    private Map<String, String> restServices = new HashMap<>();

    public String getApplicationUsername() { return applicationUsername; }
    public void setApplicationUsername(String v) { this.applicationUsername = v; }
    public String getApplicationPassword() { return applicationPassword; }
    public void setApplicationPassword(String v) { this.applicationPassword = v; }
    public Map<String, String> getRestServices() { return restServices; }
    public void setRestServices(Map<String, String> v) { this.restServices = v; }
}