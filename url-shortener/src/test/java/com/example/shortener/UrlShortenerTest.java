package com.example.shortener;

import com.example.shortener.util.Base62Encoder;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import java.net.URI;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {"spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1", "spring.jpa.hibernate.ddl-auto=create-drop"})
@AutoConfigureMockMvc
class UrlShortenerTest {
    @Autowired
    MockMvc mvc;
    @Autowired
    ObjectMapper json;

    @Test
    void encode() {
        Base62Encoder encoder = new Base62Encoder();
        assertEquals("10", encoder.encode(62));
        assertEquals("wIR", encoder.encode(125789));
    }

    @Test
    void createAndRedirect() throws Exception {
        String body = mvc.perform(post("/api/v1/shorten").contentType("application/json")
                        .content("{\"longUrl\":\"https://example.com/products\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        String path = URI.create(json.readTree(body).get("shortUrl").asText()).getPath();
        mvc.perform(get(path)).andExpect(status().isFound()).andExpect(header().string("Location", "https://example.com/products"));
    }

    @Test
    void missingKey() throws Exception {
        mvc.perform(get("/zzzzzzzzzz")).andExpect(status().isNotFound());
    }

    @Test
    void invalidUrl() throws Exception {
        mvc.perform(post("/api/v1/shorten").contentType("application/json").content("{\"longUrl\":\"javascript:alert(1)\"}")).andExpect(status().isBadRequest());
    }
}
