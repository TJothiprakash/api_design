package com.jp.apidesign.features.movies;

import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest
public class MovieControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void searchMovies_json_ok() throws Exception {
        String body = """
                {"filter":{"name":"Inception"},"page":0,"size":5,"sort":["createdAt,desc"]}
                """;
        mockMvc.perform(post("/v1/movies/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(5))
                .andExpect(jsonPath("$.sort[0]").value("createdAt,desc"));
    }

    @Test
    void searchMovies_ndjson_ok() throws Exception {
        String body = "{\"filter\":{\"name\":\"Inception\"},\"page\":0,\"size\":2}";
        mockMvc.perform(post("/v1/movies/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept("application/x-ndjson")
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", Matchers.containsString("application/x-ndjson")));
    }

    @Test
    void searchMovies_formUrlEncoded_ok() throws Exception {
        mockMvc.perform(post("/v1/movies/search")
                        .queryParam("page","1")
                        .queryParam("size","10")
                        .queryParam("sort","name,asc")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .accept(MediaType.APPLICATION_JSON)
                        .content("q=Inception"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.size").value(10));
    }

    @Test
    void searchMovies_multipart_ok() throws Exception {
        MockMultipartFile ids = new MockMultipartFile("ids.csv","ids.csv","text/csv",
                ("m1\nm2\n").getBytes(StandardCharsets.UTF_8));
        MockMultipartFile req = new MockMultipartFile("request","request","application/json",
                "{\"filter\":{\"name\":\"Inception\"},\"page\":0,\"size\":3}".getBytes(StandardCharsets.UTF_8));

        mockMvc.perform(multipart("/v1/movies/search")
                        .file(ids)
                        .file(req)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.size").value(3));
    }
}
