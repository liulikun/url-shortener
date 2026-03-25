package com.origin.urlshortener.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URI;

public class UrlValidator implements ConstraintValidator<ValidUrl, String> {
    private static final Logger LOGGER = LoggerFactory.getLogger(UrlValidator.class);

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            LOGGER.error("URL validation failed: value is null or blank");
            return false;
        }

        try {
            URI uri = URI.create(value);
            String scheme = uri.getScheme();
            boolean isValidScheme = "http".equalsIgnoreCase(scheme) ||
                    "https".equalsIgnoreCase(scheme);

            if (!isValidScheme) {
                LOGGER.error("URL validation failed for '{}': unsupported scheme '{}'", value, scheme);
            }

            return isValidScheme;
        } catch (IllegalArgumentException exception) {
            LOGGER.error("URL validation failed for '{}': {}", value, exception.getMessage());
            return false;
        }
    }
}
