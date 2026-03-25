package com.origin.urlshortener.model;

import com.origin.urlshortener.validation.ValidUrl;

public record ShortenUrlRequest(@ValidUrl String url) {
}
