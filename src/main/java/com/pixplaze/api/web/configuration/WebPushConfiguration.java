package com.pixplaze.api.web.configuration;

import com.pixplaze.api.web.configuration.properties.WebPushProperties;
import com.pixplaze.api.web.util.EcKeys;
import com.the13haven.push2u.*;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.util.ArrayList;
import java.util.List;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(WebPushProperties.class)
public class WebPushConfiguration {

    @Bean
    @Primary
    public EndpointPolicy endpointPolicy(WebPushProperties properties) {
        List<EndpointRule> rules = new ArrayList<>();

        properties.allowedOrigins().forEach(
                origin -> rules.add(EndpointRule.origin(origin)));

        properties.allowedDomains().forEach(
                domain -> rules.add(EndpointRule.domain(domain)));

        return EndpointPolicies.allowedEndpoints(
                rules.toArray(EndpointRule[]::new));
    }

    @Bean
    public VapidSigner vapidSigner(WebPushProperties properties) {
        var vapid = properties.vapid();
        final var vapidPublicKey = EcKeys.parsePublicKey(vapid.publicKey());
        final var vapidPrivateKey = EcKeys.parsePrivateKey(vapid.privateKey());

        var keys = VapidKeys.fromBase64(
                EcKeys.toVapidPublicKey(vapidPublicKey),
                EcKeys.toVapidPrivateKey(vapidPrivateKey)
        );

        return new LocalEcVapidSigner(keys);
    }

    @Bean
    public PushSender pushSender(
            VapidSigner vapidSigner,
            EndpointPolicy endpointPolicy,
            WebPushProperties properties
    ) {
        return PushSender.builder(
                vapidSigner,
                properties.vapid().subject(),
                endpointPolicy
        ).build();
    }
}