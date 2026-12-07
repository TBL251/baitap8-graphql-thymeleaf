package vn.iotstar;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:test_graphql_db;DB_CLOSE_DELAY=-1"
})
class GraphQLApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private JsonNode postGraphQL(String query, Map<String, Object> variables) throws Exception {
        String body = objectMapper.writeValueAsString(Map.of("query", query, "variables", variables));
        MvcResult result = mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString());
    }

    @Test
    void homeQueriesReturnSortedProductsAndProductsByCategory() throws Exception {
        // 1. All products ordered by unitPrice ASC
        JsonNode ascRes = postGraphQL(
                "query { productsSortedByPriceAsc { productId productName unitPrice category { categoryId categoryName } } }",
                Map.of());
        assertThat(ascRes.get("errors")).isNull();
        JsonNode products = ascRes.path("data").path("productsSortedByPriceAsc");
        assertThat(products.size()).isGreaterThanOrEqualTo(12);

        double prevPrice = -1;
        for (JsonNode p : products) {
            double price = p.get("unitPrice").asDouble();
            assertThat(price).isGreaterThanOrEqualTo(prevPrice);
            prevPrice = price;
        }

        // 2. All products of 1 category
        Long firstCategoryId = products.get(0).path("category").path("categoryId").asLong();
        JsonNode byCateRes = postGraphQL(
                "query($cid: ID!) { productsByCategory(categoryId: $cid) { productId productName category { categoryId } } }",
                Map.of("cid", firstCategoryId));
        assertThat(byCateRes.get("errors")).isNull();
        JsonNode cateProducts = byCateRes.path("data").path("productsByCategory");
        assertThat(cateProducts.size()).isGreaterThan(0);
        for (JsonNode p : cateProducts) {
            assertThat(p.path("category").path("categoryId").asLong()).isEqualTo(firstCategoryId);
        }
    }

    @Test
    void categoryAndProductCrudSearchPaginationWork() throws Exception {
        // Create Category
        JsonNode createdCate = postGraphQL(
                "mutation($input: CategoryInput!) { createCategory(input: $input) { categoryId categoryName icon } }",
                Map.of("input", Map.of("categoryName", "Camera Test", "icon", "fa-camera")));
        assertThat(createdCate.get("errors")).isNull();
        long cateId = createdCate.path("data").path("createCategory").path("categoryId").asLong();

        // Search + Paginate Category
        JsonNode searchCate = postGraphQL(
                "query($kw: String, $page: Int, $size: Int) { categories(keyword: $kw, page: $page, size: $size) { content { categoryId categoryName } totalElements totalPages page size } }",
                Map.of("kw", "Camera", "page", 0, "size", 5));
        assertThat(searchCate.path("data").path("categories").path("totalElements").asInt()).isEqualTo(1);

        // Update Category
        JsonNode updatedCate = postGraphQL(
                "mutation($id: ID!, $input: CategoryInput!) { updateCategory(id: $id, input: $input) { categoryId categoryName } }",
                Map.of("id", cateId, "input", Map.of("categoryName", "Camera Updated", "icon", "fa-video")));
        assertThat(updatedCate.path("data").path("updateCategory").path("categoryName").asText())
                .isEqualTo("Camera Updated");

        // Create Product under new Category
        JsonNode createdProd = postGraphQL(
                "mutation($input: ProductInput!) { createProduct(input: $input) { productId productName unitPrice category { categoryId } } }",
                Map.of("input", Map.of(
                        "productName", "Sony Alpha A7",
                        "quantity", 5,
                        "unitPrice", 25000000,
                        "images", "",
                        "description", "Full-frame mirrorless",
                        "discount", 5,
                        "status", 1,
                        "categoryId", cateId)));
        assertThat(createdProd.get("errors")).isNull();
        long prodId = createdProd.path("data").path("createProduct").path("productId").asLong();

        // Search + Paginate Product
        JsonNode searchProd = postGraphQL(
                "query($kw: String, $cid: ID, $page: Int, $size: Int) { products(keyword: $kw, categoryId: $cid, page: $page, size: $size) { content { productId productName } totalElements totalPages } }",
                Map.of("kw", "Sony Alpha", "cid", cateId, "page", 0, "size", 5));
        assertThat(searchProd.path("data").path("products").path("totalElements").asInt()).isEqualTo(1);

        // Update Product
        JsonNode updatedProd = postGraphQL(
                "mutation($id: ID!, $input: ProductInput!) { updateProduct(id: $id, input: $input) { productId productName unitPrice } }",
                Map.of("id", prodId, "input", Map.of(
                        "productName", "Sony Alpha A7 IV",
                        "quantity", 7,
                        "unitPrice", 27000000,
                        "images", "",
                        "description", "Updated mirrorless",
                        "discount", 0,
                        "status", 1,
                        "categoryId", cateId)));
        assertThat(updatedProd.path("data").path("updateProduct").path("productName").asText())
                .isEqualTo("Sony Alpha A7 IV");

        // Delete Product & Category
        JsonNode delProd = postGraphQL(
                "mutation($id: ID!) { deleteProduct(id: $id) }",
                Map.of("id", prodId));
        assertThat(delProd.path("data").path("deleteProduct").asBoolean()).isTrue();

        JsonNode delCate = postGraphQL(
                "mutation($id: ID!) { deleteCategory(id: $id) }",
                Map.of("id", cateId));
        assertThat(delCate.path("data").path("deleteCategory").asBoolean()).isTrue();
    }

    @Test
    void thymeleafPagesAndGraphiqlRenderSuccessfully() throws Exception {
        for (String path : List.of("/", "/categories", "/products")) {
            mockMvc.perform(get(path)).andExpect(status().isOk());
        }
        String graphiqlHtml = mockMvc.perform(get("/graphiql").param("path", "/graphql"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertThat(graphiqlHtml).contains("graphiql@3.7.2");
    }
}
