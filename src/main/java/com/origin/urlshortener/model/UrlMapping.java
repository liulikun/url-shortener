package com.origin.urlshortener.model;

import java.time.Instant;

public record UrlMapping(String code, String originalUrl, Instant createdAt) {
}
