package com.example.shortener.service;

import com.example.shortener.entity.UrlMapping;
import com.example.shortener.repository.UrlRepository;
import com.example.shortener.util.Base62Encoder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.dao.DataAccessException;
import org.springframework.beans.factory.annotation.Value;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URI;

@Service
public class UrlService {
    private final UrlRepository repository;
    private final Base62Encoder encoder;
    private final String baseUrl;

    private static final Logger log =
            LoggerFactory.getLogger(UrlService.class);

    private static final String CACHE_PREFIX = "url:";

    private final StringRedisTemplate redisTemplate;

    @Value("${url.shortener.cache-ttl-hours:24}")
    private long cacheTtlHours;

    public UrlService(UrlRepository repository, Base62Encoder encoder,
                      @Value("${url.shortener.base-url}") String baseUrl, StringRedisTemplate redisTemplate) {
        this.repository = repository;
        this.encoder = encoder;
        this.baseUrl = baseUrl.replaceAll("/+$", "") + "/";
        this.redisTemplate = redisTemplate;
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

        // Step 1: Generate Redis cache key
        String cacheKey = CACHE_PREFIX + shortKey;

        // Step 2: Check Redis cache
        try {

            String cachedUrl = redisTemplate
                    .opsForValue()
                    .get(cacheKey);

            // Step 3: Cache Hit
            if (cachedUrl != null) {

                log.info("CACHE HIT: {}", cacheKey);

                return cachedUrl;
            }

            log.info("CACHE MISS: {}", cacheKey);

        } catch (DataAccessException ex) {

            log.warn("Redis unavailable. Falling back to MySQL");
        }

        // Step 4: Retrieve original URL from MySQL
        String originalUrl = repository
                .findByShortKey(shortKey)
                .map(UrlMapping::getOriginalUrl)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Short URL not found"
                ));

        // Step 5: Store mapping in Redis
        try {

            redisTemplate.opsForValue().set(
                    cacheKey,
                    originalUrl,
                    Duration.ofHours(cacheTtlHours)
            );

            log.info("CACHE UPDATED: {}", cacheKey);

        } catch (DataAccessException ex) {

            log.warn("Unable to update Redis cache");
        }

        // Step 6: Return original URL
        return originalUrl;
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
