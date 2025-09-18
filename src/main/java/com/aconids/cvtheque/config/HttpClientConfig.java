package com.aconids.cvtheque.config;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Configuration
public class HttpClientConfig {

    @Bean
    RestTemplate iamRestTemplate(RestTemplateBuilder builder, SsoProperties sso) {
        CloseableHttpClient httpClient = HttpClients.custom()
                // .setDefaultRequestConfig(...) //timeouts
                .build();

        HttpComponentsClientHttpRequestFactory factory =
                new HttpComponentsClientHttpRequestFactory(httpClient);

        return builder
                .requestFactory(() -> factory)
                // BasicAuth technique (même credentials que tes autres appels)
                .basicAuthentication(sso.getApplicationUsername(), sso.getApplicationPassword())
                // Intercepteur: forcer SCIM headers par défaut
                .additionalInterceptors((request, body, execution) -> {
                    // SCIM recommande ces entêtes
                    request.getHeaders().setAccept(List.of(MediaType.valueOf("application/scim+json")));
                    if (request.getHeaders().getContentType() == null) {
                        request.getHeaders().setContentType(MediaType.valueOf("application/scim+json"));
                    }
                    return execution.execute(request, body);
                })
                .build();
    }
}
