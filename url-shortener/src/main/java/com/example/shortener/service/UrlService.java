package com.example.shortener.service;

import com.example.shortener.entity.UrlMapping;
import com.example.shortener.repository.UrlRepository;
import com.example.shortener.util.Base62Encoder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;

@Service
public class UrlService {
    private final UrlRepository repository;
    private final Base62Encoder encoder;
    private final String baseUrl;

    public UrlService(UrlRepository repository, Base62Encoder encoder,
                      @Value("${url.shortener.base-url}") String baseUrl) {
        this.repository = repository;
        this.encoder = encoder;
        this.baseUrl = baseUrl.replaceAll("/+$", "") + "/";
    }

    @Transactional
    public String createShortUrl(String originalUrl) {
        validate(originalUrl);
        // 1. Insert original URL and obtain a unique database ID.
        UrlMapping mapping = repository.saveAndFlush(new UrlMapping(originalUrl));
        // 2. Encode the ID into a compact short key.
        String shortKey = encoder.encode(mapping.getId());
        // 3. Store the mapping in the same transaction.
        mapping.setShortKey(shortKey);
        repository.saveAndFlush(mapping);
        // 4. Append our configured domain to create the complete URL.
        return baseUrl + shortKey;
    }

    @Transactional(readOnly = true)
    public String getOriginalUrl(String shortKey) {
        // The reverse lookup uses the stored key, not Base62 decoding.
        return repository.findByShortKey(shortKey)
                .map(UrlMapping::getOriginalUrl)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Short URL not found"));
    }

    private void validate(String url) {
        try {
            if (url == null || url.length() > 4096) throw new IllegalArgumentException();
            URI uri = URI.create(url);
            if (!("http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme()))
                    || uri.getHost() == null || uri.getUserInfo() != null) throw new IllegalArgumentException();
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Enter a valid HTTP or HTTPS URL");
        }
    }
}
