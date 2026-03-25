package com.origin.urlshortener.controller;

import com.origin.urlshortener.model.ShortenUrlRequest;
import com.origin.urlshortener.model.UrlMappingResponse;
import com.origin.urlshortener.service.UrlShortenerService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping
public class UrlShortenerController {
    public static final String API_V1_PREFIX = "/api/v1";

    @Autowired
    private UrlShortenerService urlShortenerService;

    @PostMapping(API_V1_PREFIX + "/urls")
    public ResponseEntity<UrlMappingResponse> shortenUrl(
            @Valid @RequestBody ShortenUrlRequest request
    ) {
        UrlMappingResponse response = urlShortenerService.shorten(request.url());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{code}")
    public ResponseEntity<Void> redirectToOriginal(@PathVariable String code) {
        String originalUrl = urlShortenerService.getOriginalUrl(code);
        return ResponseEntity.status(HttpStatus.FOUND)
                .header(HttpHeaders.LOCATION, originalUrl)
                .build();
    }

    @GetMapping(API_V1_PREFIX + "/urls/{code}")
    public ResponseEntity<UrlMappingResponse> getUrlInfo(
            @PathVariable String code) {
        UrlMappingResponse response = urlShortenerService.getUrlInfo(code);
        return ResponseEntity.ok(response);
    }
}
