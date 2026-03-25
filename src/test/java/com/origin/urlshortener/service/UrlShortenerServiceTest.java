package com.origin.urlshortener.service;

import com.origin.urlshortener.exception.UrlNotFoundException;
import com.origin.urlshortener.model.UrlMappingResponse;
import org.junit.jupiter.api.Test;

import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class UrlShortenerServiceTest {

    private final UrlShortenerService urlShortenerService = new UrlShortenerService();

    @Test
    void shouldCreateShortUrlForOriginalUrl() {
        var originalUrl = "https://spring.io/projects/spring-boot";
        var response = urlShortenerService.shorten(originalUrl);

        assertNotNull(response.code());
        assertEquals(6, response.code().length());
        assertEquals(UrlShortenerService.SHORT_URL_HOST + "/" + response.code(), response.shortUrl());
        assertEquals(originalUrl, response.originalUrl());
        assertNotNull(response.createdAt());
    }

    @Test
    void shouldReturnExistingMappingWhenUrlWasAlreadyShortened() {
        var originalUrl = "https://spring.io/projects/spring-boot";
        var firstResponse = urlShortenerService.shorten(originalUrl);
        var secondResponse = urlShortenerService.shorten(originalUrl);

        assertEquals(firstResponse, secondResponse);
    }

    @Test
    void shouldReturnOriginalUrlForExistingCode() {
        var originalUrl = "https://spring.io/projects/spring-boot";
        var response = urlShortenerService.shorten(originalUrl);
        var resolvedUrl = urlShortenerService.getOriginalUrl(response.code());

        assertEquals(originalUrl, resolvedUrl);
    }

    @Test
    void shouldReturnUrlInfoForExistingCode() {
        var originalUrl = "https://spring.io/projects/spring-boot";
        var shortened = urlShortenerService.shorten(originalUrl);
        var urlInfo = urlShortenerService.getUrlInfo(shortened.code());

        assertEquals(shortened, urlInfo);
    }

    @Test
    void shouldThrowWhenCodeDoesNotExist() {
        assertThrows(UrlNotFoundException.class, () -> urlShortenerService.getOriginalUrl("missing1"));
        assertThrows(UrlNotFoundException.class, () -> urlShortenerService.getUrlInfo("missing1"));
    }
}
