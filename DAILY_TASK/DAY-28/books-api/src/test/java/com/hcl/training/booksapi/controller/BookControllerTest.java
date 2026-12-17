package com.hcl.training.booksapi.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void crudAndSearchLifecycleWorks() throws Exception {
        String createPayload = """
                {
                  "title": "Head First Java",
                  "author": "Kathy Sierra",
                  "isbn": "978-0596009205",
                  "price": 42.50,
                  "publishedYear": 2005
                }
                """;

        MvcResult createResult = mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPayload))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/v1/books/")))
                .andExpect(jsonPath("$.title").value("Head First Java"))
                .andReturn();

        String location = createResult.getResponse().getHeader("Location");
        String createdId = location.substring(location.lastIndexOf('/') + 1);

        mockMvc.perform(get("/api/v1/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));

        mockMvc.perform(get("/api/v1/books/" + createdId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.author").value("Kathy Sierra"));

        String updatePayload = """
                {
                  "title": "Head First Java 3rd Edition",
                  "author": "Kathy Sierra & Trisha Gee",
                  "isbn": "978-1491910771",
                  "price": 54.99,
                  "publishedYear": 2022
                }
                """;

        mockMvc.perform(put("/api/v1/books/" + createdId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatePayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Head First Java 3rd Edition"))
                .andExpect(jsonPath("$.price").value(54.99));

        mockMvc.perform(patch("/api/v1/books/" + createdId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"price\": 49.00}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price").value(49.00))
                .andExpect(jsonPath("$.title").value("Head First Java 3rd Edition"));

        mockMvc.perform(get("/api/v1/books/search").param("title", "java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));

        mockMvc.perform(delete("/api/v1/books/" + createdId))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        mockMvc.perform(get("/api/v1/books/" + createdId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
