package com.origin.urlshortener.service;

import com.origin.urlshortener.exception.UrlNotFoundException;
import com.origin.urlshortener.model.UrlMapping;
import com.origin.urlshortener.model.UrlMappingResponse;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class UrlShortenerService {

    public static final String SHORT_URL_HOST = "http://localhost:8080";
    private static final String BASE62 = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    private static final int CODE_LENGTH = 6;
    private static final int MAX_GENERATION_ATTEMPTS = 20;

    private final SecureRandom secureRandom = new SecureRandom();
    private final Map<String, UrlMapping> mappingsByCode = new ConcurrentHashMap<>();
    private final Map<String, String> codesByOriginalUrl = new ConcurrentHashMap<>();

    public UrlMappingResponse shorten(String originalUrl) {
        String existingCode = codesByOriginalUrl.get(originalUrl);
        if (existingCode != null) {
            UrlMapping existing = mappingsByCode.get(existingCode);
            if (existing != null) {
                return toResponse(existing);
            }
        }

        UrlMapping mapping = createMapping(originalUrl);
        UrlMapping winner = mappingsByCode.computeIfAbsent(mapping.code(), ignored -> mapping);
        codesByOriginalUrl.putIfAbsent(originalUrl, winner.code());
        return toResponse(mappingsByCode.get(codesByOriginalUrl.get(originalUrl)));
    }

    public String getOriginalUrl(String code) {
        return getMapping(code).originalUrl();
    }

    public UrlMappingResponse getUrlInfo(String code) {
        return toResponse(getMapping(code));
    }

    private UrlMapping getMapping(String code) {
        UrlMapping mapping = mappingsByCode.get(code);
        if (mapping == null) {
            throw new UrlNotFoundException(code);
        }
        return mapping;
    }

    private UrlMapping createMapping(String originalUrl) {
        for (int attempt = 0; attempt < MAX_GENERATION_ATTEMPTS; attempt++) {
            String code = generateCode();
            if (!mappingsByCode.containsKey(code)) {
                return new UrlMapping(code, originalUrl, Instant.now().truncatedTo(ChronoUnit.SECONDS));
            }
        }
        throw new IllegalStateException("Unable to generate a unique short URL code");
    }

    private UrlMappingResponse toResponse(UrlMapping mapping) {
        return new UrlMappingResponse(
                mapping.code(),
                SHORT_URL_HOST + "/" + mapping.code(),
                mapping.originalUrl(),
                mapping.createdAt()
        );
    }

    private String generateCode() {
        StringBuilder builder = new StringBuilder(CODE_LENGTH);
        for (int i = 0; i < CODE_LENGTH; i++) {
            int index = secureRandom.nextInt(BASE62.length());
            builder.append(BASE62.charAt(index));
        }
        return builder.toString();
    }
}
