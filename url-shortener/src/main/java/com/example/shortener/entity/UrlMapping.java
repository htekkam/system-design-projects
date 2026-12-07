package com.example.shortener.entity;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "url_mapping")
public class UrlMapping {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, length = 20)
    private String shortKey;
    @Column(nullable = false, length = 4096)
    private String originalUrl;
    @Column(nullable = false)
    private Instant createdAt;

    protected UrlMapping() {
    }

    public UrlMapping(String originalUrl) {
        this.originalUrl = originalUrl;
        this.createdAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getShortKey() {
        return shortKey;
    }

    public void setShortKey(String shortKey) {
        this.shortKey = shortKey;
    }

    public String getOriginalUrl() {
        return originalUrl;
    }
}
