package com.aconids.cvtheque.config;
import org.springframework.boot.context.properties.ConfigurationProperties;
import java.util.HashMap;
import java.util.Map;
@ConfigurationProperties(prefix = "application.security.sso")
public class SsoProperties {
    private String applicationUsername;
    private String applicationPassword;
    private Map<String, String> restServices = new HashMap<>();
    private Map<String, String> soapServices;
    private String iamProviderUrl;
    private String applicationRole;
    private String iamPrincipalAdmin;
    private String defaultAdminId;


    public String getIamProviderUrl() { return iamProviderUrl; }
    public void setIamProviderUrl(String iamProviderUrl) { this.iamProviderUrl = iamProviderUrl; }

    public String getApplicationRole() { return applicationRole; }
    public void setApplicationRole(String applicationRole) { this.applicationRole = applicationRole; }

    public String getIamPrincipalAdmin() { return iamPrincipalAdmin; }
    public void setIamPrincipalAdmin(String iamPrincipalAdmin) { this.iamPrincipalAdmin = iamPrincipalAdmin; }

    public String getDefaultAdminId() { return defaultAdminId; }
    public void setDefaultAdminId(String defaultAdminId) { this.defaultAdminId = defaultAdminId; }
    public String getApplicationUsername() { return applicationUsername; }
    public void setApplicationUsername(String v) { this.applicationUsername = v; }
    public String getApplicationPassword() { return applicationPassword; }
    public void setApplicationPassword(String v) { this.applicationPassword = v; }
    public Map<String, String> getRestServices() { return restServices; }
    public void setRestServices(Map<String, String> v) { this.restServices = v; }

    public Map<String, String> getSoapServices() {
        return soapServices;
    }

    public void setSoapServices(Map<String, String> soapServices) {
        this.soapServices = soapServices;
    }
}