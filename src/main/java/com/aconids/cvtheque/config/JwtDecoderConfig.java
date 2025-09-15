package com.aconids.cvtheque.config;

import com.nimbusds.jose.JOSEObjectType;
import com.nimbusds.jose.proc.DefaultJOSEObjectTypeVerifier;
import com.nimbusds.jose.proc.SecurityContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;

import java.util.Set;

@Configuration
public class JwtDecoderConfig {

    @Value("${spring.security.oauth2.resourceserver.jwt.jwk-set-uri:}")
    private String jwkSetUri;

    @Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri:}")
    private String issuerUri;

    @Bean
    JwtDecoder jwtDecoder() {
        NimbusJwtDecoder decoder =
                (issuerUri != null && !issuerUri.isBlank())
                        ? NimbusJwtDecoder.withIssuerLocation(issuerUri)
                        .jwtProcessorCustomizer(processor -> processor.setJWSTypeVerifier(
                                new DefaultJOSEObjectTypeVerifier<SecurityContext>(
                                        Set.of(JOSEObjectType.JWT, new JOSEObjectType("at+jwt"))
                                )
                        ))
                        .build()
                        : NimbusJwtDecoder.withJwkSetUri(jwkSetUri)
                        .jwtProcessorCustomizer(processor -> processor.setJWSTypeVerifier(
                                new DefaultJOSEObjectTypeVerifier<SecurityContext>(
                                        Set.of(JOSEObjectType.JWT, new JOSEObjectType("at+jwt"))
                                )
                        ))
                        .build();
        return decoder;
    }
}