package com.englishlearner.support.bootstrap;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.bootstrap")
public record BootstrapProperties(
    boolean enabled,
    String username,
    String password,
    String email,
    String invitationCode,
    int invitationMaxUses,
    int invitationValidDays,
    String adminUsername,
    String adminPassword,
    String adminEmail
) {}
