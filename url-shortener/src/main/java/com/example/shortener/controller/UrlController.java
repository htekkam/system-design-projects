package com.example.shortener.controller;

import com.example.shortener.dto.ShortenRequest;
import com.example.shortener.dto.ShortenResponse;
import com.example.shortener.service.UrlService;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
public class UrlController {
    private final UrlService service;

    public UrlController(UrlService service) {
        this.service = service;
    }

    @PostMapping("/api/v1/shorten")
    public ResponseEntity<ShortenResponse> shorten(@RequestBody ShortenRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(new ShortenResponse(service.createShortUrl(request.longUrl())));
    }

    @GetMapping("/{shortKey:[a-zA-Z0-9]+}")
    public ResponseEntity<Void> redirect(@PathVariable String shortKey) {
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(service.getOriginalUrl(shortKey)))
                .cacheControl(CacheControl.noStore()).build();
    }
}
