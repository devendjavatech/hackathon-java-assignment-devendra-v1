package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.ws.rs.core.MediaType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@QuarkusTest
public class WarehouseSearchIT {

    private static final String BASE_PATH = "/warehouse";
    private static final String SEARCH_PATH = "/warehouse/search";

    /**
     * Prepare test data via REST calls.
     * This makes test deterministic and independent.
     */
    @BeforeEach
    void setupTestData() {

        createWarehouse("SEARCH-1", "AMSTERDAM-001", 50, 10);
        createWarehouse("SEARCH-2", "AMSTERDAM-001", 70, 20);
        createWarehouse("SEARCH-3", "ZWOLLE-001", 30, 5);
        createWarehouse("SEARCH-4", "TILBURG-001", 90, 40);

        // Archive one warehouse to verify exclusion
        given()
                .when()
                .delete(BASE_PATH + "/SEARCH-3")
                .then()
                .statusCode(anyOf(is(204), is(200)));
    }

    private static void createWarehouse(String code, String location, int capacity, int stock) {
        String json = """
                {
                    "businessUnitCode": "%s",
                    "location": "%s",
                    "capacity": %d,
                    "stock": %d
                }
                """.formatted(code, location, capacity, stock);

        given()
                .contentType(MediaType.APPLICATION_JSON)
                .body(json)
                .when()
                .post(BASE_PATH)
                .then()
                .statusCode(anyOf(is(200), is(201)));
    }

    // ----------------------------------------
    // 1️⃣ Filter by location
    // ----------------------------------------
    @Test
    public void testFilterByLocation() {
        given()
                .queryParam("location", "AMSTERDAM-001")
                .when()
                .get(SEARCH_PATH)
                .then()
                .statusCode(200)
                .body("location", everyItem(equalTo("AMSTERDAM-001")));
    }

    // ----------------------------------------
    // 2️⃣ Filter by capacity range (AND logic)
    // ----------------------------------------
    @Test
    public void testFilterByCapacityRange() {
        given()
                .queryParam("minCapacity", 40)
                .queryParam("maxCapacity", 80)
                .when()
                .get(SEARCH_PATH)
                .then()
                .statusCode(200)
                .body("capacity", everyItem(allOf(
                        greaterThanOrEqualTo(40),
                        lessThanOrEqualTo(80)
                )));
    }

    // ----------------------------------------
    // 3️⃣ Archived warehouses must be excluded
    // ----------------------------------------
    @Test
    public void testArchivedExcluded() {
        given()
                .when()
                .get(SEARCH_PATH)
                .then()
                .statusCode(200)
                .body("businessUnitCode", not(hasItem("SEARCH-3")));
    }

    // ----------------------------------------
    // 4️⃣ Pagination works
    // ----------------------------------------
    @Test
    public void testPagination() {
        given()
                .queryParam("page", 0)
                .queryParam("pageSize", 2)
                .when()
                .get(SEARCH_PATH)
                .then()
                .statusCode(200)
                .body("size()", lessThanOrEqualTo(2));
    }

    // ----------------------------------------
    // 5️⃣ Sorting works (capacity desc)
    // ----------------------------------------
    @Test
    public void testSortingByCapacityDesc() {

        var capacities =
                given()
                        .queryParam("sortBy", "capacity")
                        .queryParam("sortOrder", "desc")
                        .when()
                        .get(SEARCH_PATH)
                        .then()
                        .statusCode(200)
                        .extract()
                        .jsonPath()
                        .getList("capacity", Integer.class);

        for (int i = 0; i < capacities.size() - 1; i++) {
            assertTrue(
                    capacities.get(i) >= capacities.get(i + 1),
                    "Capacities not sorted descending: " + capacities
            );
        }
    }
}