package com.expensetracker.transaction;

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

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
class TransactionControllerTests extends AbstractIntegrationTest {

    private static final String MISSING_ID = "000000000000000000000000";

    @Autowired
    MockMvc mvc;

    @Autowired
    MongoTemplate mongo;

    private String aliceToken;
    private String bobToken;
    private String aliceFood;
    private String aliceSalary;
    private String bobCategory;

    @BeforeEach
    void setUp() throws Exception {
        // remove, а не drop — чтобы не потерять индексы
        mongo.remove(new Query(), "users");
        mongo.remove(new Query(), "categories");
        mongo.remove(new Query(), "transactions");
        aliceToken = registerAndGetToken("alice@example.com");
        bobToken = registerAndGetToken("bob@example.com");
        aliceFood = createCategory(aliceToken, "Еда");
        aliceSalary = createCategory(aliceToken, "Зарплата");
        bobCategory = createCategory(bobToken, "Чужая");
    }

    @Test
    void endpointsRequireToken() throws Exception {
        mvc.perform(get("/api/transactions")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/transactions").contentType(MediaType.APPLICATION_JSON)
                        .content(body("EXPENSE", "10", aliceFood, "2026-12-01", null)))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/transactions/" + MISSING_ID)).andExpect(status().isUnauthorized());
        mvc.perform(delete("/api/transactions/" + MISSING_ID)).andExpect(status().isUnauthorized());
    }

    @Test
    void createReturnsCreatedTransactionWithNormalizedFields() throws Exception {
        create(aliceToken, "EXPENSE", "1234.5", aliceFood, "2026-12-01", "  Продукты  ")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.type").value("EXPENSE"))
                .andExpect(jsonPath("$.amount").value(1234.5))
                .andExpect(jsonPath("$.categoryId").value(aliceFood))
                .andExpect(jsonPath("$.date").value("2026-12-01"))
                .andExpect(jsonPath("$.description").value("Продукты"))
                .andExpect(jsonPath("$.createdAt", notNullValue()))
                .andExpect(jsonPath("$.userId").doesNotExist());

        create(aliceToken, "INCOME", "100", aliceSalary, "2026-12-01", "   ")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.description").doesNotExist());
    }

    @Test
    void createWithInvalidBodyReturnsBadRequest() throws Exception {
        create(aliceToken, "EXPENSE", "0", "bad-id", "2026-12-01", "x".repeat(201))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.amount").value("должна быть больше нуля"))
                .andExpect(jsonPath("$.errors.categoryId").value("некорректный идентификатор"))
                .andExpect(jsonPath("$.errors.description", notNullValue()));

        create(aliceToken, "EXPENSE", "1.234", aliceFood, "2026-12-01", null)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.amount", notNullValue()));

        mvc.perform(withToken(post("/api/transactions"), aliceToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.type", notNullValue()))
                .andExpect(jsonPath("$.errors.amount", notNullValue()))
                .andExpect(jsonPath("$.errors.categoryId", notNullValue()))
                .andExpect(jsonPath("$.errors.date", notNullValue()));
    }

    @Test
    void createWithUnknownTypeReturnsBadRequest() throws Exception {
        create(aliceToken, "GIFT", "10", aliceFood, "2026-12-01", null).andExpect(status().isBadRequest());
    }

    @Test
    void foreignOrMissingCategoryReturnsNotFound() throws Exception {
        create(aliceToken, "EXPENSE", "10", bobCategory, "2026-12-01", null).andExpect(status().isNotFound());
        create(aliceToken, "EXPENSE", "10", MISSING_ID, "2026-12-01", null).andExpect(status().isNotFound());

        String id = createAndGetId(aliceToken, "EXPENSE", "10", aliceFood, "2026-12-01");
        update(aliceToken, id, "EXPENSE", "10", bobCategory, "2026-12-01", null).andExpect(status().isNotFound());
    }

    @Test
    void getReturnsOwnTransaction() throws Exception {
        String id = createAndGetId(aliceToken, "EXPENSE", "10", aliceFood, "2026-12-01");

        mvc.perform(withToken(get("/api/transactions/" + id), aliceToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.amount").value(10.0));
    }

    @Test
    void updateReplacesFields() throws Exception {
        String id = createAndGetId(aliceToken, "EXPENSE", "10", aliceFood, "2026-12-01");

        update(aliceToken, id, "INCOME", "99.99", aliceSalary, "2026-11-30", "Аванс")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.type").value("INCOME"))
                .andExpect(jsonPath("$.amount").value(99.99))
                .andExpect(jsonPath("$.categoryId").value(aliceSalary))
                .andExpect(jsonPath("$.date").value("2026-11-30"))
                .andExpect(jsonPath("$.description").value("Аванс"));
    }

    @Test
    void foreignOrMissingTransactionReturnsNotFound() throws Exception {
        String bobTransaction = createAndGetId(bobToken, "EXPENSE", "10", bobCategory, "2026-12-01");

        for (String id : new String[]{bobTransaction, MISSING_ID}) {
            mvc.perform(withToken(get("/api/transactions/" + id), aliceToken)).andExpect(status().isNotFound());
            update(aliceToken, id, "EXPENSE", "1", aliceFood, "2026-12-01", null).andExpect(status().isNotFound());
            mvc.perform(withToken(delete("/api/transactions/" + id), aliceToken)).andExpect(status().isNotFound());
        }

        mvc.perform(withToken(get("/api/transactions/" + bobTransaction), bobToken)).andExpect(status().isOk());
    }

    @Test
    void invalidIdInPathReturnsBadRequest() throws Exception {
        mvc.perform(withToken(get("/api/transactions/not-an-id"), aliceToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.id").value("некорректный идентификатор"));
        mvc.perform(withToken(delete("/api/transactions/not-an-id"), aliceToken))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deleteRemovesTransaction() throws Exception {
        String id = createAndGetId(aliceToken, "EXPENSE", "10", aliceFood, "2026-12-01");

        mvc.perform(withToken(delete("/api/transactions/" + id), aliceToken)).andExpect(status().isNoContent());
        mvc.perform(withToken(get("/api/transactions/" + id), aliceToken)).andExpect(status().isNotFound());
    }

    @Test
    void listReturnsOnlyOwnTransactionsNewestFirst() throws Exception {
        String older = createAndGetId(aliceToken, "EXPENSE", "1", aliceFood, "2026-11-01");
        String newest = createAndGetId(aliceToken, "INCOME", "2", aliceSalary, "2026-12-05");
        String middle = createAndGetId(aliceToken, "EXPENSE", "3", aliceFood, "2026-11-20");
        createAndGetId(bobToken, "EXPENSE", "4", bobCategory, "2026-12-06");

        mvc.perform(withToken(get("/api/transactions"), aliceToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[*].id", contains(newest, middle, older)))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(20))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(1));
    }

    @Test
    void listAppliesFilters() throws Exception {
        String nov = createAndGetId(aliceToken, "EXPENSE", "1", aliceFood, "2026-11-15");
        String decExpense = createAndGetId(aliceToken, "EXPENSE", "2", aliceFood, "2026-12-01");
        String decIncome = createAndGetId(aliceToken, "INCOME", "3", aliceSalary, "2026-12-31");

        mvc.perform(withToken(get("/api/transactions").param("from", "2026-12-01").param("to", "2026-12-31"), aliceToken))
                .andExpect(jsonPath("$.items[*].id", contains(decIncome, decExpense)));
        mvc.perform(withToken(get("/api/transactions").param("to", "2026-11-30"), aliceToken))
                .andExpect(jsonPath("$.items[*].id", contains(nov)));
        mvc.perform(withToken(get("/api/transactions").param("categoryId", aliceFood), aliceToken))
                .andExpect(jsonPath("$.items[*].id", contains(decExpense, nov)));
        mvc.perform(withToken(get("/api/transactions").param("type", "INCOME"), aliceToken))
                .andExpect(jsonPath("$.items[*].id", contains(decIncome)));
        mvc.perform(withToken(get("/api/transactions").param("type", "EXPENSE").param("from", "2026-12-01"), aliceToken))
                .andExpect(jsonPath("$.items[*].id", contains(decExpense)))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void listIsPaginated() throws Exception {
        for (int day = 1; day <= 5; day++) {
            createAndGetId(aliceToken, "EXPENSE", String.valueOf(day), aliceFood, "2026-12-0" + day);
        }

        mvc.perform(withToken(get("/api/transactions").param("page", "1").param("size", "2"), aliceToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items", hasSize(2)))
                .andExpect(jsonPath("$.items[0].date").value("2026-12-03"))
                .andExpect(jsonPath("$.items[1].date").value("2026-12-02"))
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.totalElements").value(5))
                .andExpect(jsonPath("$.totalPages").value(3));
        mvc.perform(withToken(get("/api/transactions").param("page", "3").param("size", "2"), aliceToken))
                .andExpect(jsonPath("$.items", hasSize(0)));
    }

    @Test
    void listWithInvalidParamsReturnsBadRequest() throws Exception {
        mvc.perform(withToken(get("/api/transactions").param("size", "0"), aliceToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.size", notNullValue()));
        mvc.perform(withToken(get("/api/transactions").param("size", "101"), aliceToken))
                .andExpect(status().isBadRequest());
        mvc.perform(withToken(get("/api/transactions").param("page", "-1"), aliceToken))
                .andExpect(status().isBadRequest());
        mvc.perform(withToken(get("/api/transactions").param("categoryId", "bad"), aliceToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.categoryId").value("некорректный идентификатор"));
        mvc.perform(withToken(get("/api/transactions").param("from", "2026-12-02").param("to", "2026-12-01"), aliceToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.from", notNullValue()));
        mvc.perform(withToken(get("/api/transactions").param("from", "not-a-date"), aliceToken))
                .andExpect(status().isBadRequest());
    }

    @Test
    void summaryAggregatesOwnTransactionsInPeriod() throws Exception {
        createAndGetId(aliceToken, "EXPENSE", "100.10", aliceFood, "2026-12-01");
        createAndGetId(aliceToken, "EXPENSE", "50.25", aliceFood, "2026-12-31");
        createAndGetId(aliceToken, "INCOME", "1000", aliceSalary, "2026-12-15");
        createAndGetId(aliceToken, "EXPENSE", "70", aliceSalary, "2026-12-20");
        // вне периода и чужая — не попадают
        createAndGetId(aliceToken, "EXPENSE", "999", aliceFood, "2026-11-30");
        createAndGetId(aliceToken, "INCOME", "999", aliceSalary, "2027-01-01");
        createAndGetId(bobToken, "EXPENSE", "999", bobCategory, "2026-12-10");

        mvc.perform(withToken(get("/api/transactions/summary")
                        .param("from", "2026-12-01").param("to", "2026-12-31"), aliceToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.from").value("2026-12-01"))
                .andExpect(jsonPath("$.to").value("2026-12-31"))
                .andExpect(jsonPath("$.income").value(1000.0))
                .andExpect(jsonPath("$.expense").value(220.35))
                .andExpect(jsonPath("$.balance").value(779.65))
                .andExpect(jsonPath("$.count").value(4))
                .andExpect(jsonPath("$.categories", hasSize(3)))
                // от большей суммы к меньшей
                .andExpect(jsonPath("$.categories[0].categoryId").value(aliceSalary))
                .andExpect(jsonPath("$.categories[0].type").value("INCOME"))
                .andExpect(jsonPath("$.categories[0].total").value(1000.0))
                .andExpect(jsonPath("$.categories[1].categoryId").value(aliceFood))
                .andExpect(jsonPath("$.categories[1].type").value("EXPENSE"))
                .andExpect(jsonPath("$.categories[1].total").value(150.35))
                .andExpect(jsonPath("$.categories[1].count").value(2))
                .andExpect(jsonPath("$.categories[2].categoryId").value(aliceSalary))
                .andExpect(jsonPath("$.categories[2].type").value("EXPENSE"))
                .andExpect(jsonPath("$.categories[2].total").value(70.0));
    }

    @Test
    void summaryOfEmptyPeriodIsZero() throws Exception {
        mvc.perform(withToken(get("/api/transactions/summary")
                        .param("from", "2026-12-01").param("to", "2026-12-31"), aliceToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.income").value(0.0))
                .andExpect(jsonPath("$.expense").value(0.0))
                .andExpect(jsonPath("$.balance").value(0.0))
                .andExpect(jsonPath("$.count").value(0))
                .andExpect(jsonPath("$.categories", hasSize(0)));
    }

    @Test
    void summaryWithInvalidParamsReturnsBadRequest() throws Exception {
        mvc.perform(get("/api/transactions/summary").param("from", "2026-12-01").param("to", "2026-12-31"))
                .andExpect(status().isUnauthorized());
        mvc.perform(withToken(get("/api/transactions/summary").param("from", "2026-12-01"), aliceToken))
                .andExpect(status().isBadRequest());
        mvc.perform(withToken(get("/api/transactions/summary")
                        .param("from", "2026-12-02").param("to", "2026-12-01"), aliceToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.from", notNullValue()));
    }

    @Test
    void summaryPeriodIsLimitedToOneYear() throws Exception {
        mvc.perform(withToken(get("/api/transactions/summary")
                        .param("from", "2026-01-01").param("to", "2026-12-31"), aliceToken))
                .andExpect(status().isOk());
        mvc.perform(withToken(get("/api/transactions/summary")
                        .param("from", "2026-01-01").param("to", "2027-01-01"), aliceToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.to", notNullValue()));
    }

    @Test
    void categoryWithTransactionsCannotBeDeleted() throws Exception {
        String id = createAndGetId(aliceToken, "EXPENSE", "10", aliceFood, "2026-12-01");

        mvc.perform(withToken(delete("/api/categories/" + aliceFood), aliceToken))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Категория используется"));

        mvc.perform(withToken(delete("/api/transactions/" + id), aliceToken)).andExpect(status().isNoContent());
        mvc.perform(withToken(delete("/api/categories/" + aliceFood), aliceToken)).andExpect(status().isNoContent());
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

    private String createCategory(String token, String name) throws Exception {
        String response = mvc.perform(withToken(post("/api/categories"), token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "%s", "color": "#000000", "icon": "tag"}
                                """.formatted(name)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(response, "$.id");
    }

    private ResultActions create(String token, String type, String amount, String categoryId, String date,
                                 String description) throws Exception {
        return mvc.perform(withToken(post("/api/transactions"), token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body(type, amount, categoryId, date, description)));
    }

    private String createAndGetId(String token, String type, String amount, String categoryId, String date)
            throws Exception {
        String response = create(token, type, amount, categoryId, date, null)
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(response, "$.id");
    }

    private ResultActions update(String token, String id, String type, String amount, String categoryId, String date,
                                 String description) throws Exception {
        return mvc.perform(withToken(put("/api/transactions/" + id), token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body(type, amount, categoryId, date, description)));
    }

    private static MockHttpServletRequestBuilder withToken(MockHttpServletRequestBuilder request, String token) {
        return request.header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
    }

    private static String body(String type, String amount, String categoryId, String date, String description) {
        String descriptionJson = description == null ? "null" : "\"" + description + "\"";
        return """
                {"type": "%s", "amount": %s, "categoryId": "%s", "date": "%s", "description": %s}
                """.formatted(type, amount, categoryId, date, descriptionJson);
    }
}
