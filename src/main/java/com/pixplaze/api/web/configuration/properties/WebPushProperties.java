package com.pixplaze.api.web.configuration.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties("app.security.web-push")
public record WebPushProperties(
        Vapid vapid,
        List<String> allowedOrigins,
        List<String> allowedDomains
) {
    public record Vapid(
            String publicKey,
            String privateKey,
            String subject
    ) {}
}