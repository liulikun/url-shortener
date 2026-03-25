package com.origin.urlshortener.validation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UrlValidatorTest {

    private final UrlValidator urlValidator = new UrlValidator();

    @Test
    void shouldAcceptHttpUrl() {
        assertTrue(urlValidator.isValid("http://example.com", null));
    }

    @Test
    void shouldAcceptHttpsUrl() {
        assertTrue(urlValidator.isValid("https://example.com/path", null));
    }

    @Test
    void shouldRejectUrlWithUnsupportedScheme() {
        assertFalse(urlValidator.isValid("ftp://example.com/resource", null));
    }

    @Test
    void shouldRejectMalformedUrl() {
        assertFalse(urlValidator.isValid("not-a-valid-url", null));
    }

    @Test
    void shouldRejectBlankUrl() {
        assertFalse(urlValidator.isValid("   ", null));
    }

    @Test
    void shouldRejectNullUrl() {
        assertFalse(urlValidator.isValid(null, null));
    }
}
