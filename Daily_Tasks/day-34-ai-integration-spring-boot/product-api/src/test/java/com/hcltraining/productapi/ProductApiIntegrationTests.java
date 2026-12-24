package com.hcltraining.productapi;

import com.hcltraining.productapi.entity.Product;
import com.hcltraining.productapi.repository.ProductRepository;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultMatcher;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ProductApiIntegrationTests {
    @Autowired private MockMvc mockMvc;
    @Autowired private ProductRepository productRepository;

    @BeforeEach
    void clearProducts() {
        productRepository.deleteAll();
    }

    @Test
    void createAndReadProductReturnsDtoAndResourceLocation() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(productJson("Keyboard", "Mechanical keyboard", "79.95", 12)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Keyboard"))
                .andExpect(jsonPath("$.description").value("Mechanical keyboard"))
                .andExpect(jsonPath("$.price").value(79.95))
                .andExpect(jsonPath("$.quantity").value(12))
                .andReturn();

        long id = idFromLocation(result.getResponse().getHeader("Location"));
        mockMvc.perform(get("/api/products/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.name").value("Keyboard"));
    }

    @Test
    void replaceAndDeleteProductReturnsExpectedStatuses() throws Exception {
        long id = createProduct("Desk", "Standing desk", "350.00", 3);

        mockMvc.perform(put("/api/products/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(productJson("Desk Pro", "Updated desk", "399.50", 2)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Desk Pro"))
                .andExpect(jsonPath("$.price").value(399.50))
                .andExpect(jsonPath("$.quantity").value(2));

        mockMvc.perform(delete("/api/products/{id}", id))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/products/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Product not found"));
    }

    @Test
    void listProductsUsesPageableAndSortsResults() throws Exception {
        productRepository.saveAll(List.of(
                new Product("Basic", "Basic product", new BigDecimal("10.00"), 1),
                new Product("Middle", "Middle product", new BigDecimal("20.00"), 2),
                new Product("Premium", "Premium product", new BigDecimal("30.00"), 3)));

        mockMvc.perform(get("/api/products")
                        .param("page", "0")
                        .param("size", "1")
                        .param("sort", "price,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(1))
                .andExpect(jsonPath("$.content[0].name").value("Premium"));

        mockMvc.perform(get("/api/products")
                        .param("page", "0")
                        .param("size", "2")
                        .param("sort", "price,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.content[0].name").value("Premium"))
                .andExpect(jsonPath("$.content[1].name").value("Middle"));

        mockMvc.perform(get("/api/products")
                        .param("page", "0")
                        .param("size", "100")
                        .param("sort", "price,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(100))
                .andExpect(jsonPath("$.totalElements").value(3));
    }

    @Test
    void invalidPostFieldsReturnProblemDetail() throws Exception {
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":" ","description":"Bad product","price":-2,"quantity":-1}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation failed"))
                .andExpect(jsonPath("$.fieldErrors.length()").value(3));
    }

    @Test
    void invalidPutFieldsReturnProblemDetail() throws Exception {
        long id = createProduct("Valid", "Valid product", "10.00", 1);

        mockMvc.perform(put("/api/products/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"","description":"Invalid product","price":0,"quantity":-1}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("about:blank"))
                .andExpect(jsonPath("$.title").value("Validation failed"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors.length()").value(3));
    }

    @Test
    void malformedJsonReturnsProblemDetail() throws Exception {
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Incomplete\""))
                .andExpect(problem(HttpStatus.BAD_REQUEST.value(), "Malformed request",
                        "Request body is missing or contains invalid JSON."));
    }

    @Test
    void zeroAndNegativeProductIdsReturnProblemDetail() throws Exception {
        for (String id : List.of("0", "-1")) {
            mockMvc.perform(get("/api/products/{id}", id))
                    .andExpect(problem(HttpStatus.BAD_REQUEST.value(), "Invalid request",
                            "Product id must be positive."));
            mockMvc.perform(put("/api/products/{id}", id)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(productJson("Valid", "Valid product", "10.00", 1)))
                    .andExpect(problem(HttpStatus.BAD_REQUEST.value(), "Invalid request",
                            "Product id must be positive."));
            mockMvc.perform(delete("/api/products/{id}", id))
                    .andExpect(problem(HttpStatus.BAD_REQUEST.value(), "Invalid request",
                            "Product id must be positive."));
        }
    }

    @Test
    void invalidPaginationAndSortReturnProblemDetail() throws Exception {
        mockMvc.perform(get("/api/products").param("page", "-1"))
                .andExpect(problem(HttpStatus.BAD_REQUEST.value(), "Invalid request",
                        "Page number cannot be negative."));
        mockMvc.perform(get("/api/products").param("page", "invalid"))
                .andExpect(problem(HttpStatus.BAD_REQUEST.value(), "Invalid request",
                        "Invalid value for parameter 'page'."));
        mockMvc.perform(get("/api/products").param("size", "0"))
                .andExpect(problem(HttpStatus.BAD_REQUEST.value(), "Invalid request",
                        "Page size must be between 1 and 100."));
        mockMvc.perform(get("/api/products").param("size", "-1"))
                .andExpect(problem(HttpStatus.BAD_REQUEST.value(), "Invalid request",
                        "Page size must be between 1 and 100."));
        mockMvc.perform(get("/api/products").param("size", "101"))
                .andExpect(problem(HttpStatus.BAD_REQUEST.value(), "Invalid request",
                        "Page size must be between 1 and 100."));
        mockMvc.perform(get("/api/products").param("sort", "unknown,asc"))
                .andExpect(problem(HttpStatus.BAD_REQUEST.value(), "Invalid request",
                        "Unsupported sort field. Allowed fields: id, name, description, price, quantity."));
    }

    @Test
    void missingProductReturnsNotFoundForReadUpdateAndDelete() throws Exception {
        mockMvc.perform(get("/api/products/{id}", 999999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Product not found: 999999"));

        mockMvc.perform(put("/api/products/{id}", 999999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(productJson("Missing", "Missing item", "1.00", 0)))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/api/products/{id}", 999999L))
                .andExpect(status().isNotFound());
    }

    private long createProduct(String name, String description, String price, int quantity)
            throws Exception {
        MvcResult result = mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(productJson(name, description, price, quantity)))
                .andExpect(status().isCreated())
                .andReturn();
        return idFromLocation(result.getResponse().getHeader("Location"));
    }

    private String productJson(String name, String description, String price, int quantity) {
        return """
                {"name":"%s","description":"%s","price":%s,"quantity":%d}
                """.formatted(name, description, price, quantity);
    }

    private long idFromLocation(String location) {
        assertThat(location).isNotBlank();
        return Long.parseLong(location.substring(location.lastIndexOf('/') + 1));
    }

    private ResultMatcher problem(int statusCode, String title, String detail) {
        return result -> {
            status().is(statusCode).match(result);
            jsonPath("$.type").value("about:blank").match(result);
            jsonPath("$.title").value(title).match(result);
            jsonPath("$.status").value(statusCode).match(result);
            jsonPath("$.detail").value(detail).match(result);
            jsonPath("$.instance").exists().match(result);
        };
    }
}
