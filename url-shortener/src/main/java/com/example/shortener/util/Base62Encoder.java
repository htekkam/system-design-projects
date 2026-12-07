package com.example.shortener.util;

import org.springframework.stereotype.Component;

@Component
public class Base62Encoder {
    private static final String ALPHABET = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";

    public String encode(long id) {
        if (id < 0) throw new IllegalArgumentException("ID must be nonnegative");
        if (id == 0) return "0";
        StringBuilder result = new StringBuilder();
        while (id > 0) {
            result.append(ALPHABET.charAt((int) (id % 62)));
            id /= 62;
        }
        return result.reverse().toString();
    }
}
