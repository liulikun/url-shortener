package com.origin.urlshortener.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.origin.urlshortener.model.UrlMappingResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static com.origin.urlshortener.controller.UrlShortenerController.API_V1_PREFIX;
import static com.origin.urlshortener.service.UrlShortenerService.SHORT_URL_HOST;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class UrlShortenerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldShortenUrl() throws Exception {
        var url = "https://spring.io/projects/spring-boot";
        var payload = String.format("""
                {"url": "%s"}
                """, url);
        mockMvc.perform(post(API_V1_PREFIX + "/urls")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").isNotEmpty())
                .andExpect(jsonPath("$.shortUrl", startsWith(SHORT_URL_HOST)))
                .andExpect(jsonPath("$.originalUrl").value(url));
    }

    @Test
    void shouldRedirectToOriginalUrl() throws Exception {
        var url = "https://spring.io/projects/spring-boot";
        var payload = String.format("""
                {"url": "%s"}
                """, url);
        var responseBody = mockMvc.perform(post(API_V1_PREFIX + "/urls")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andReturn()
                .getResponse()
                .getContentAsString();

        var mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        var urlMappingResponse = mapper.readValue(responseBody, UrlMappingResponse.class);

        mockMvc.perform(get("/{code}", urlMappingResponse.code()))
                .andExpect(status().isFound())
                .andExpect(header().string("Location", url));
    }

    @Test
    void shouldRejectInvalidUrl() throws Exception {
        mockMvc.perform(post(API_V1_PREFIX + "/urls")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"url":"ftp://abc.com"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("URL must be a valid http or https URL"));
    }

    @Test
    void shouldReturnNotFoundForUnknownCode() throws Exception {
        var code = "invalid-url";
        mockMvc.perform(get("/{code}", code))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Short URL not found for code: " + code));
    }
}
