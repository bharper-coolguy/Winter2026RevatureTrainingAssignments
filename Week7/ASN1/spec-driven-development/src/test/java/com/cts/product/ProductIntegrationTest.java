package com.cts.product;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.cts.product.entity.Product;
import com.cts.product.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class ProductIntegrationTest {

    private static final String PRODUCTS_URL = "/api/products";
    private static final int BAD_REQUEST = 400;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ProductRepository productRepository;

    @BeforeEach
    void clearProducts() {
        productRepository.deleteAll();
    }

    @Test
    @DisplayName("RULE-001: Accept minimum, maximum, and whitespace-padded valid product names")
    void acceptsProductNameBoundaries() throws Exception {
        assertNotNull(createThroughApi("abc", "Description", 10.0, 1, "BOOKS"));
        assertNotNull(createThroughApi("abcd", "Description", 10.0, 1, "BOOKS"));
        assertNotNull(createThroughApi("x".repeat(49), "Description", 10.0, 1, "BOOKS"));
        assertNotNull(createThroughApi("x".repeat(50), "Description", 10.0, 1, "BOOKS"));
        assertNotNull(createThroughApi("  def  ", "Description", 10.0, 1, "BOOKS"));
    }

    @ParameterizedTest(name = "RULE-001, RULE-009: {0}")
    @MethodSource("invalidNameRequests")
    @DisplayName("RULE-001, RULE-009: Reject invalid names without changing stored products")
    void rejectsInvalidNamesWithoutChangingStorage(String scenario, Map<String, Object> request) throws Exception {
        assertRejectedCreateWithoutChanges(request, BAD_REQUEST);
    }

    static Stream<Arguments> invalidNameRequests() {
        return Stream.of(
                Arguments.of("name immediately below minimum length", payload("ab", "Description", 10.0, 1, "BOOKS")),
                Arguments.of("name above maximum length", payload("x".repeat(51), "Description", 10.0, 1, "BOOKS")),
                Arguments.of("null name", payload(null, "Description", 10.0, 1, "BOOKS")),
                Arguments.of("empty name", payload("", "Description", 10.0, 1, "BOOKS")),
                Arguments.of("whitespace-only name", payload("   ", "Description", 10.0, 1, "BOOKS")),
                Arguments.of("missing name", without("name", payload("Valid Name", "Description", 10.0, 1, "BOOKS"))));
    }

    @Test
    @DisplayName("RULE-002: Accept the smallest positive price, just below the maximum, and the maximum")
    void acceptsPriceBoundaries() throws Exception {
        assertNotNull(createThroughApi("Smallest Price", "Description", Double.MIN_VALUE, 1, "BOOKS"));
        assertNotNull(createThroughApi("Below Maximum Price", "Description", Math.nextDown(100000.0), 1, "BOOKS"));
        assertNotNull(createThroughApi("Maximum Price", "Description", 100000.0, 1, "BOOKS"));
    }

    @ParameterizedTest(name = "RULE-002, RULE-009: {0}")
    @MethodSource("invalidPriceRequests")
    @DisplayName("RULE-002, RULE-009: Reject out-of-range or missing prices without changing storage")
    void rejectsInvalidPricesWithoutChangingStorage(String scenario, Map<String, Object> request) throws Exception {
        assertRejectedCreateWithoutChanges(request, BAD_REQUEST);
    }

    static Stream<Arguments> invalidPriceRequests() {
        return Stream.of(
                Arguments.of("price immediately below zero", payload("Price Test", "Description", Math.nextDown(0.0), 1, "BOOKS")),
                Arguments.of("zero price", payload("Price Test", "Description", 0.0, 1, "BOOKS")),
                Arguments.of("negative price", payload("Price Test", "Description", -1.0, 1, "BOOKS")),
                Arguments.of("price immediately above maximum", payload("Price Test", "Description", Math.nextUp(100000.0), 1, "BOOKS")),
                Arguments.of("null price", payload("Price Test", "Description", null, 1, "BOOKS")),
                Arguments.of("missing price", without("price", payload("Price Test", "Description", 10.0, 1, "BOOKS"))));
    }

    @Test
    @DisplayName("RULE-003: Accept minimum and maximum quantities")
    void acceptsQuantityBoundaries() throws Exception {
        assertNotNull(createThroughApi("Minimum Quantity", "Description", 10.0, 0, "BOOKS"));
        assertNotNull(createThroughApi("Above Minimum Quantity", "Description", 10.0, 1, "BOOKS"));
        assertNotNull(createThroughApi("Below Maximum Quantity", "Description", 10.0, 999, "BOOKS"));
        assertNotNull(createThroughApi("Maximum Quantity", "Description", 10.0, 1000, "BOOKS"));
    }

    @ParameterizedTest(name = "RULE-003, RULE-009: {0}")
    @MethodSource("invalidQuantityRequests")
    @DisplayName("RULE-003, RULE-009: Reject out-of-range or missing quantities without changing storage")
    void rejectsInvalidQuantitiesWithoutChangingStorage(String scenario, Map<String, Object> request) throws Exception {
        assertRejectedCreateWithoutChanges(request, BAD_REQUEST);
    }

    static Stream<Arguments> invalidQuantityRequests() {
        return Stream.of(
                Arguments.of("quantity immediately below minimum", payload("Quantity Test", "Description", 10.0, -1, "BOOKS")),
                Arguments.of("quantity immediately above maximum", payload("Quantity Test", "Description", 10.0, 1001, "BOOKS")),
                Arguments.of("null quantity", payload("Quantity Test", "Description", 10.0, null, "BOOKS")),
                Arguments.of("missing quantity", without("quantity", payload("Quantity Test", "Description", 10.0, 1, "BOOKS"))));
    }

    @Test
    @DisplayName("RULE-004: Accept every documented product category")
    void acceptsAllowedCategories() throws Exception {
        for (String category : List.of("ELECTRONICS", "BOOKS", "CLOTHING", "GROCERY")) {
            assertNotNull(createThroughApi("Category " + category, "Description", 10.0, 1, category));
        }
    }

    @ParameterizedTest(name = "RULE-004, RULE-009: {0}")
    @MethodSource("invalidCategoryRequests")
    @DisplayName("RULE-004, RULE-009: Reject invalid or missing categories without changing storage")
    void rejectsInvalidCategoriesWithoutChangingStorage(String scenario, Map<String, Object> request) throws Exception {
        assertRejectedCreateWithoutChanges(request, BAD_REQUEST);
    }

    static Stream<Arguments> invalidCategoryRequests() {
        return Stream.of(
                Arguments.of("unsupported category", payload("Category Test", "Description", 10.0, 1, "TOYS")),
                Arguments.of("lowercase category", payload("Category Test", "Description", 10.0, 1, "books")),
                Arguments.of("empty category", payload("Category Test", "Description", 10.0, 1, "")),
                Arguments.of("null category", payload("Category Test", "Description", 10.0, 1, null)),
                Arguments.of("missing category", without("category", payload("Category Test", "Description", 10.0, 1, "BOOKS"))));
    }

    @Test
    @DisplayName("RULE-005, RULE-009: Reject case-insensitive duplicate name and category without changing storage")
    void rejectsCaseInsensitiveDuplicateWithoutChangingStorage() throws Exception {
        createThroughApi("Example Product", "Description", 10.0, 1, "BOOKS");
        List<ProductState> before = databaseSnapshot();

        MvcResult duplicate = postProduct(payload("eXAMPLE pRODUCT", "Other description", 20.0, 2, "BOOKS"));
        assertEquals(409, duplicate.getResponse().getStatus());
        assertEquals(before, databaseSnapshot());

        assertNotNull(createThroughApi("EXAMPLE PRODUCT", "Description", 10.0, 1, "CLOTHING"));
    }

    @Test
    @DisplayName("RULE-006: Retrieve an existing product with HTTP 200 and its specified fields")
    void retrievesExistingProduct() throws Exception {
        long id = createThroughApi("Sample Product", "Description", 19.95, 5, "BOOKS");

        mockMvc.perform(get(PRODUCTS_URL + "/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.name").value("Sample Product"))
                .andExpect(jsonPath("$.description").value("Description"))
                .andExpect(jsonPath("$.price").value(19.95))
                .andExpect(jsonPath("$.quantity").value(5))
                .andExpect(jsonPath("$.category").value("BOOKS"));
    }

    @Test
    @DisplayName("RULE-006: Return HTTP 404 when retrieving a non-existing product")
    void returnsNotFoundForMissingProductRetrieval() throws Exception {
        createThroughApi("Stored Product", "Description", 10.0, 1, "BOOKS");
        long missingId = missingId();
        List<ProductState> before = databaseSnapshot();

        mockMvc.perform(get(PRODUCTS_URL + "/" + missingId))
                .andExpect(status().isNotFound());
        assertEquals(before, databaseSnapshot());
    }

    @Test
    @DisplayName("RULE-007, RULE-009: Update an existing product and preserve its ID")
    void updatesExistingProductWithoutChangingId() throws Exception {
        long id = createThroughApi("Original Product", "Original description", 10.0, 1, "BOOKS");
        Map<String, Object> updated = payload("Updated Product", "Updated description", 25.5, 8, "CLOTHING");

        mockMvc.perform(put(PRODUCTS_URL + "/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.name").value("Updated Product"))
                .andExpect(jsonPath("$.description").value("Updated description"))
                .andExpect(jsonPath("$.price").value(25.5))
                .andExpect(jsonPath("$.quantity").value(8))
                .andExpect(jsonPath("$.category").value("CLOTHING"));

        assertEquals(id, productRepository.findById(id).orElseThrow().getId());
    }

    @ParameterizedTest(name = "RULE-007, RULE-009: {0}")
    @MethodSource("invalidUpdateRequests")
    @DisplayName("RULE-001, RULE-002, RULE-003, RULE-004, RULE-007, RULE-009: Reject invalid updates without changing storage")
    void rejectsInvalidUpdatesWithoutChangingStorage(String scenario, Map<String, Object> request) throws Exception {
        long id = createThroughApi("Stored Product", "Original description", 10.0, 1, "BOOKS");
        assertRejectedUpdateWithoutChanges(id, request, BAD_REQUEST);
    }

    static Stream<Arguments> invalidUpdateRequests() {
        return Stream.of(
                Arguments.of("RULE-001: name below minimum", payload("ab", "Changed", 10.0, 1, "BOOKS")),
                Arguments.of("RULE-001: name above maximum", payload("x".repeat(51), "Changed", 10.0, 1, "BOOKS")),
                Arguments.of("RULE-002: zero price", payload("Changed Name", "Changed", 0.0, 1, "BOOKS")),
                Arguments.of("RULE-002: price above maximum", payload("Changed Name", "Changed", Math.nextUp(100000.0), 1, "BOOKS")),
                Arguments.of("RULE-003: quantity below minimum", payload("Changed Name", "Changed", 10.0, -1, "BOOKS")),
                Arguments.of("RULE-003: quantity above maximum", payload("Changed Name", "Changed", 10.0, 1001, "BOOKS")),
                Arguments.of("RULE-004: unsupported category", payload("Changed Name", "Changed", 10.0, 1, "TOYS")),
                Arguments.of("RULE-004: missing category", without("category", payload("Changed Name", "Changed", 10.0, 1, "BOOKS"))));
    }

    @Test
    @DisplayName("RULE-007, RULE-009: Return HTTP 404 for an update to a non-existing product without changing storage")
    void returnsNotFoundForMissingProductUpdateWithoutChangingStorage() throws Exception {
        createThroughApi("Stored Product", "Description", 10.0, 1, "BOOKS");
        long missingId = missingId();
        List<ProductState> before = databaseSnapshot();

        MvcResult result = putProduct(missingId, payload("Updated Product", "Description", 20.0, 2, "CLOTHING"));

        assertEquals(404, result.getResponse().getStatus());
        assertEquals(before, databaseSnapshot());
    }

    @Test
    @DisplayName("RULE-008: Delete an existing product with HTTP 204 and no response body")
    void deletesExistingProduct() throws Exception {
        long id = createThroughApi("Product to Delete", "Description", 10.0, 1, "BOOKS");

        MvcResult result = mockMvc.perform(delete(PRODUCTS_URL + "/" + id))
                .andExpect(status().isNoContent())
                .andReturn();

        assertEquals("", result.getResponse().getContentAsString());
        assertTrue(productRepository.findById(id).isEmpty());
    }

    @Test
    @DisplayName("RULE-008: Return HTTP 404 when deleting a non-existing product without changing storage")
    void returnsNotFoundForMissingProductDeleteWithoutChangingStorage() throws Exception {
        createThroughApi("Stored Product", "Description", 10.0, 1, "BOOKS");
        long missingId = missingId();
        List<ProductState> before = databaseSnapshot();

        mockMvc.perform(delete(PRODUCTS_URL + "/" + missingId))
                .andExpect(status().isNotFound());
        assertEquals(before, databaseSnapshot());
    }

    @Test
    @DisplayName("RULE-010: Return HTTP 200 and an empty array when no products exist")
    void returnsEmptyProductList() throws Exception {
        mockMvc.perform(get(PRODUCTS_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    @DisplayName("RULE-010: Return all existing products in the product list")
    void returnsAllProducts() throws Exception {
        long firstId = createThroughApi("First Product", "First description", 10.0, 2, "BOOKS");
        long secondId = createThroughApi("Second Product", "Second description", 20.0, 3, "GROCERY");

        MvcResult result = mockMvc.perform(get(PRODUCTS_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andReturn();
        JsonNode products = objectMapper.readTree(result.getResponse().getContentAsString());
        assertEquals(2, products.size());
        boolean foundFirst = false;
        boolean foundSecond = false;
        for (JsonNode product : products) {
            foundFirst |= product.get("id").asLong() == firstId && product.get("name").asText().equals("First Product");
            foundSecond |= product.get("id").asLong() == secondId && product.get("name").asText().equals("Second Product");
        }
        assertTrue(foundFirst);
        assertTrue(foundSecond);
    }

    private long createThroughApi(String name, String description, Double price, Integer quantity, String category) throws Exception {
        MvcResult result = postProduct(payload(name, description, price, quantity, category));
        assertEquals(201, result.getResponse().getStatus());
        JsonNode response = objectMapper.readTree(result.getResponse().getContentAsString());
        assertNotNull(response.get("id"));
        return response.get("id").asLong();
    }

    private void assertRejectedCreateWithoutChanges(Map<String, Object> request, int expectedStatus) throws Exception {
        createThroughApi("Stored Product", "Existing data", 10.0, 1, "BOOKS");
        List<ProductState> before = databaseSnapshot();

        MvcResult result = postProduct(request);

        assertEquals(expectedStatus, result.getResponse().getStatus());
        assertEquals(before, databaseSnapshot());
    }

    private void assertRejectedUpdateWithoutChanges(long id, Map<String, Object> request, int expectedStatus) throws Exception {
        List<ProductState> before = databaseSnapshot();

        MvcResult result = putProduct(id, request);

        assertEquals(expectedStatus, result.getResponse().getStatus());
        assertEquals(before, databaseSnapshot());
    }

    private MvcResult postProduct(Map<String, Object> request) throws Exception {
        return mockMvc.perform(post(PRODUCTS_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(request)))
                .andReturn();
    }

    private MvcResult putProduct(long id, Map<String, Object> request) throws Exception {
        return mockMvc.perform(put(PRODUCTS_URL + "/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(request)))
                .andReturn();
    }

    private long missingId() {
        long candidate = 1;
        while (productRepository.existsById(candidate)) {
            candidate++;
        }
        return candidate;
    }

    private List<ProductState> databaseSnapshot() {
        List<ProductState> snapshot = new ArrayList<>();
        productRepository.findAll().stream()
                .sorted(Comparator.comparing(Product::getId))
                .forEach(product -> snapshot.add(new ProductState(product.getId(), product.getName(),
                        product.getDescription(), product.getPrice(), product.getQuantity(), product.getCategory())));
        return snapshot;
    }

    private static Map<String, Object> payload(String name, String description, Double price, Integer quantity,
            String category) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("name", name);
        payload.put("description", description);
        payload.put("price", price);
        payload.put("quantity", quantity);
        payload.put("category", category);
        return payload;
    }

    private static Map<String, Object> without(String field, Map<String, Object> payload) {
        payload.remove(field);
        return payload;
    }

    private record ProductState(Long id, String name, String description, Double price, Integer quantity, String category) {
    }
}
