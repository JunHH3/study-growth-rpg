package com.studygrowthrpg.auth.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class EmailVerificationLinkBuilder {

    private final String baseUrl;

    public EmailVerificationLinkBuilder(@Value("${app.base-url") String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String buildVerificationLink(String rawToken) {

        return UriComponentsBuilder.fromUriString(baseUrl)
                .pathSegment("api", "auth", "verify")
                .queryParam("toekn", "{token}")
                .encode()
                .buildAndExpand(rawToken)
                .toString();
    }
}
