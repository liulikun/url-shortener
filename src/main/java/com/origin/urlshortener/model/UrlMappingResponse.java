package com.origin.urlshortener.model;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

public record UrlMappingResponse(
        String code,
        String shortUrl,
        String originalUrl,
        Instant createdAt
) {
}
