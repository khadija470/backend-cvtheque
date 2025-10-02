package com.aconids.cvtheque.iam.services.impl;
import axis2.apache.org.xsd.*;
import axis2.apache.org.xsd.ObjectFactory;
import com.aconids.cvtheque.config.SsoProperties;
import com.aconids.cvtheque.config.security.soap.SecurityInterceptor;
import com.aconids.cvtheque.iam.services.interfaces.IIdentityApplicationManagementService;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.client.support.BasicAuthenticationInterceptor;
import org.springframework.oxm.UnmarshallingFailureException;
import org.springframework.oxm.jaxb.Jaxb2Marshaller;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.ws.client.core.support.WebServiceGatewaySupport;
import org.springframework.ws.client.support.interceptor.ClientInterceptor;
import org.wso2.carbon.identity.application.common.model.xsd.*;
import java.util.List;

@Service
public class IdentityApplicationManagementServiceImpl extends WebServiceGatewaySupport implements IIdentityApplicationManagementService {

    private final SsoProperties properties;
    private final RestTemplate restTemplate;

    public IdentityApplicationManagementServiceImpl(SsoProperties properties, RestTemplateBuilder restTemplateBuilder) {
        this.properties = properties;
        this.restTemplate = restTemplateBuilder.build();
        this.restTemplate.getInterceptors().add(new BasicAuthenticationInterceptor(properties.getApplicationUsername(), properties.getApplicationPassword()));

        Jaxb2Marshaller marshaller = new Jaxb2Marshaller();
        marshaller.setContextPaths("axis2.apache.org.xsd", "org.wso2.carbon.um.ws.service");
        ClientInterceptor[] interceptors = new ClientInterceptor[]{new SecurityInterceptor(properties.getApplicationUsername(), properties.getApplicationPassword())};
        setInterceptors(interceptors);
        setMarshaller(marshaller);
        setUnmarshaller(marshaller);
    }

    private ServiceProvider getApplicationServiceProvider(String applicationName) {
        org.wso2.carbon.identity.application.common.model.xsd.ObjectFactory objectFactory = new org.wso2.carbon.identity.application.common.model.xsd.ObjectFactory();
        GetApplication getApplication = new GetApplication();
        getApplication.setApplicationName(objectFactory.createServiceProviderApplicationName(applicationName));
        GetApplicationResponse getApplicationResponse = (GetApplicationResponse) getWebServiceTemplate().marshalSendAndReceive(properties.getSoapServices().get("application"), getApplication);
        assert getApplicationResponse != null && getApplicationResponse.getReturn() != null && getApplicationResponse.getReturn().getValue() != null;
        return getApplicationResponse.getReturn().getValue();
    }

    private void updateApplicationServiceProvider(ServiceProvider serviceProvider) {
        ObjectFactory appObjectFactory = new ObjectFactory();
        UpdateApplication updateApplication = new UpdateApplication();
        updateApplication.setServiceProvider(appObjectFactory.createUpdateApplicationServiceProvider(serviceProvider));
        try {
            getWebServiceTemplate().marshalSendAndReceive(properties.getSoapServices().get("application"), updateApplication);
        } catch (UnmarshallingFailureException ignored) {}
    }

    @Override
    public void updateRemoteApplicationPermissions(String applicationName, List<String> permissions) {
        ServiceProvider serviceProvider = getApplicationServiceProvider(applicationName);
        org.wso2.carbon.identity.application.common.model.xsd.ObjectFactory objectFactory = new org.wso2.carbon.identity.application.common.model.xsd.ObjectFactory();
        for (String permission: permissions) {
            ApplicationPermission applicationPermission = new ApplicationPermission();
            applicationPermission.setValue(objectFactory.createApplicationPermissionValue(permission));
            serviceProvider.getPermissionAndRoleConfig().getValue().getPermissions().add(applicationPermission);
        }
        updateApplicationServiceProvider(serviceProvider);
    }

}
