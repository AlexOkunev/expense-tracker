package com.expensetracker.category;

import com.expensetracker.AbstractIntegrationTest;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
class CategoryControllerTests extends AbstractIntegrationTest {

    private static final String MISSING_ID = "000000000000000000000000";

    @Autowired
    MockMvc mvc;

    @Autowired
    MongoTemplate mongo;

    private String aliceToken;
    private String bobToken;

    @BeforeEach
    void setUp() throws Exception {
        // remove, а не drop — чтобы не потерять уникальные индексы
        mongo.remove(new Query(), "users");
        mongo.remove(new Query(), "categories");
        mongo.remove(new Query(), "transactions");
        aliceToken = registerAndGetToken("alice@example.com");
        bobToken = registerAndGetToken("bob@example.com");
    }

    @Test
    void endpointsRequireToken() throws Exception {
        mvc.perform(get("/api/categories")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/categories").contentType(MediaType.APPLICATION_JSON).content(body("Еда", "#ffffff", "apple")))
                .andExpect(status().isUnauthorized());
        mvc.perform(put("/api/categories/" + MISSING_ID).contentType(MediaType.APPLICATION_JSON)
                        .content(body("Еда", "#ffffff", "apple")))
                .andExpect(status().isUnauthorized());
        mvc.perform(delete("/api/categories/" + MISSING_ID)).andExpect(status().isUnauthorized());
    }

    @Test
    void createReturnsCreatedCategoryWithNormalizedFields() throws Exception {
        create(aliceToken, "  Продукты  ", "#4caf50", "shopping-cart")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.name").value("Продукты"))
                .andExpect(jsonPath("$.color").value("#4CAF50"))
                .andExpect(jsonPath("$.icon").value("shopping-cart"))
                .andExpect(jsonPath("$.createdAt", notNullValue()))
                .andExpect(jsonPath("$.userId").doesNotExist());
    }

    @Test
    void listReturnsOnlyOwnCategoriesSortedCaseInsensitively() throws Exception {
        create(aliceToken, "транспорт", "#000000", "car").andExpect(status().isCreated());
        create(aliceToken, "Аптека", "#111111", "pill").andExpect(status().isCreated());
        create(bobToken, "Чужая", "#222222", "lock").andExpect(status().isCreated());

        mvc.perform(withToken(get("/api/categories"), aliceToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name").value("Аптека"))
                .andExpect(jsonPath("$[1].name").value("транспорт"));
    }

    @Test
    void getReturnsOwnCategory() throws Exception {
        String id = createAndGetId(aliceToken, "Еда");

        mvc.perform(withToken(get("/api/categories/" + id), aliceToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.name").value("Еда"));
    }

    @Test
    void createWithInvalidBodyReturnsBadRequest() throws Exception {
        create(aliceToken, " ", "red", "Bad Icon")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name", notNullValue()))
                .andExpect(jsonPath("$.errors.color").value("должен быть в формате #RRGGBB"))
                .andExpect(jsonPath("$.errors.icon", notNullValue()));
    }

    @Test
    void createWithMissingFieldsReturnsBadRequest() throws Exception {
        mvc.perform(withToken(post("/api/categories"), aliceToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name", notNullValue()))
                .andExpect(jsonPath("$.errors.color", notNullValue()))
                .andExpect(jsonPath("$.errors.icon", notNullValue()));
    }

    @Test
    void updateWithInvalidBodyReturnsBadRequest() throws Exception {
        String id = createAndGetId(aliceToken, "Еда");

        update(aliceToken, id, "", "#12345", "apple")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name", notNullValue()))
                .andExpect(jsonPath("$.errors.color", notNullValue()));
    }

    @Test
    void invalidIdInPathReturnsBadRequest() throws Exception {
        mvc.perform(withToken(get("/api/categories/not-an-id"), aliceToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.id").value("некорректный идентификатор"));
        update(aliceToken, "not-an-id", "Еда", "#FFFFFF", "apple")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.id", notNullValue()));
        mvc.perform(withToken(delete("/api/categories/not-an-id"), aliceToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.id", notNullValue()));
    }

    @Test
    void duplicateNameInDifferentCaseReturnsConflict() throws Exception {
        create(aliceToken, "Еда", "#000000", "apple").andExpect(status().isCreated());

        create(aliceToken, " ЕДА ", "#FFFFFF", "pizza")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void sameNameForDifferentUsersIsAllowed() throws Exception {
        create(aliceToken, "Еда", "#000000", "apple").andExpect(status().isCreated());
        create(bobToken, "Еда", "#000000", "apple").andExpect(status().isCreated());
    }

    @Test
    void updateReplacesFields() throws Exception {
        String id = createAndGetId(aliceToken, "Еда");

        update(aliceToken, id, "Рестораны", "#abcdef", "utensils")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.name").value("Рестораны"))
                .andExpect(jsonPath("$.color").value("#ABCDEF"))
                .andExpect(jsonPath("$.icon").value("utensils"));
    }

    @Test
    void updateChangingOnlyCaseOfOwnNameIsAllowed() throws Exception {
        String id = createAndGetId(aliceToken, "еда");

        update(aliceToken, id, "Еда", "#000000", "apple")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Еда"));
    }

    @Test
    void updateToNameOfAnotherCategoryReturnsConflict() throws Exception {
        createAndGetId(aliceToken, "Еда");
        String id = createAndGetId(aliceToken, "Транспорт");

        update(aliceToken, id, "еда", "#000000", "apple").andExpect(status().isConflict());
    }

    @Test
    void foreignOrMissingCategoryReturnsNotFound() throws Exception {
        String bobCategoryId = createAndGetId(bobToken, "Чужая");

        for (String id : new String[]{bobCategoryId, MISSING_ID}) {
            mvc.perform(withToken(get("/api/categories/" + id), aliceToken)).andExpect(status().isNotFound());
            update(aliceToken, id, "Моя", "#000000", "apple").andExpect(status().isNotFound());
            mvc.perform(withToken(delete("/api/categories/" + id), aliceToken)).andExpect(status().isNotFound());
        }

        // категория Боба не пострадала
        mvc.perform(withToken(get("/api/categories/" + bobCategoryId), bobToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Чужая"));
    }

    @Test
    void deleteRemovesCategory() throws Exception {
        String id = createAndGetId(aliceToken, "Еда");

        mvc.perform(withToken(delete("/api/categories/" + id), aliceToken)).andExpect(status().isNoContent());

        mvc.perform(withToken(get("/api/categories"), aliceToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
        mvc.perform(withToken(get("/api/categories/" + id), aliceToken)).andExpect(status().isNotFound());
    }

    private String registerAndGetToken(String email) throws Exception {
        String response = mvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "User", "email": "%s", "password": "secret-password"}
                                """.formatted(email)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(response, "$.accessToken");
    }

    private ResultActions create(String token, String name, String color, String icon) throws Exception {
        return mvc.perform(withToken(post("/api/categories"), token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body(name, color, icon)));
    }

    private String createAndGetId(String token, String name) throws Exception {
        String response = create(token, name, "#000000", "tag")
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(response, "$.id");
    }

    private ResultActions update(String token, String id, String name, String color, String icon) throws Exception {
        return mvc.perform(withToken(put("/api/categories/" + id), token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body(name, color, icon)));
    }

    private static MockHttpServletRequestBuilder withToken(MockHttpServletRequestBuilder request, String token) {
        return request.header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
    }

    private static String body(String name, String color, String icon) {
        return """
                {"name": "%s", "color": "%s", "icon": "%s"}
                """.formatted(name, color, icon);
    }
}
