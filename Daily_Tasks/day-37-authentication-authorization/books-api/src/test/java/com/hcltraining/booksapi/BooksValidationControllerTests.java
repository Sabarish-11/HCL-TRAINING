package com.hcltraining.booksapi;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class BooksValidationControllerTests {
    @Autowired MockMvc mockMvc;

    @Test
    void acceptsValidBookAndSupportsXmlResponse() throws Exception {
        mockMvc.perform(post("/api/books").contentType(MediaType.APPLICATION_JSON)
                        .with(TestAuth.admin())
                        .content(book("Java APIs", "A. Author", "9780134685991", "39.95")))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.isbn").value("9780134685991"));

        mockMvc.perform(get("/api/books").with(TestAuth.user())
                        .accept(MediaType.APPLICATION_XML))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML));
    }

    @Test
    void reportsRequiredFieldsAndInvalidIsbnAsProblemDetail() throws Exception {
        mockMvc.perform(post("/api/books").contentType(MediaType.APPLICATION_JSON)
                        .with(TestAuth.admin())
                        .content(book(" ", "", "bad", "-1")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").exists())
                .andExpect(jsonPath("$.title").value("Request validation failed"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.instance").value("/api/books"))
                .andExpect(jsonPath("$.fieldErrors[?(@.field == 'title')]" ).exists())
                .andExpect(jsonPath("$.fieldErrors[?(@.field == 'author')]" ).exists())
                .andExpect(jsonPath("$.fieldErrors[?(@.field == 'isbn')]" ).exists())
                .andExpect(jsonPath("$.fieldErrors[?(@.field == 'price')]" ).exists());
    }

    @Test
    void invalidBookNegotiatesProblemDetailWhenAcceptIsProblemJson() throws Exception {
        mockMvc.perform(post("/api/books")
                        .with(TestAuth.admin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_PROBLEM_JSON)
                        .content(book(" ", "James Gosling", "9780134685991", "599.00")))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("about:blank"))
                .andExpect(jsonPath("$.title").value("Request validation failed"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors[?(@.field == 'title')]" ).exists());
    }

    @Test
    void acceptsValidIsbn10AndRejectsInvalidPatchWithoutChangingOmittedFields() throws Exception {
        String created = mockMvc.perform(post("/api/books")
                        .with(TestAuth.admin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(book("Original title", "Original author", "0306406152", "20")))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long id = Long.parseLong(created.replaceAll("(?s).*\\\"id\\\"\\s*:\\s*(\\d+).*", "$1"));

        mockMvc.perform(patch("/api/books/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .with(TestAuth.admin())
                        .content("{\"title\":\"   \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[?(@.field == 'title')]" ).exists());

        mockMvc.perform(patch("/api/books/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .with(TestAuth.admin())
                        .content("{\"price\":25.0}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Original title"))
                .andExpect(jsonPath("$.author").value("Original author"))
                .andExpect(jsonPath("$.isbn").value("0306406152"))
                .andExpect(jsonPath("$.price").value(25.0));
    }

    @Test
    void missingBookRemainsNotFound() throws Exception {
        mockMvc.perform(get("/api/books/999999").with(TestAuth.user()))
                .andExpect(status().isNotFound());
    }

    private String book(String title, String author, String isbn, String price) {
        return "{\"title\":\"" + title + "\",\"author\":\"" + author
                + "\",\"isbn\":\"" + isbn + "\",\"price\":" + price + "}";
    }
}
