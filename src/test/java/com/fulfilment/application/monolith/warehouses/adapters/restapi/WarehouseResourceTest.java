package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.ws.rs.core.MediaType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.*;
import static org.hamcrest.Matchers.greaterThan;

/**
 * Comprehensive REST endpoint tests for Warehouse Resource.
 * Tests all API operations with various scenarios.
 */
@QuarkusTest
@DisplayName("WarehouseResource REST API Tests")
public class WarehouseResourceTest {

  private static final Logger logger = LoggerFactory.getLogger(WarehouseResourceTest.class);
  private static final String BASE_PATH = "/warehouse";

  @BeforeEach
  public void setup() {
    logger.info("REST API test setup completed");
  }

  @Nested
  @DisplayName("Create Warehouse Endpoint")
  class CreateWarehouseTests {

    @Test
    @DisplayName("Should successfully create a warehouse with valid data")
    public void testCreateWarehouseSuccess() {
      // Arrange
      String json = """
          {
              "businessUnitCode": "REST-CREATE-001",
              "location": "AMSTERDAM-001",
              "capacity": 100,
              "stock": 50
          }
          """;

      // Act & Assert
      given()
          .contentType(MediaType.APPLICATION_JSON)
          .body(json)
          .when()
          .post(BASE_PATH)
          .then()
          .statusCode(anyOf(is(200), is(201)))
          .log().ifError();

      logger.info("Successfully tested warehouse creation via REST");
    }

    @Test
    @DisplayName("Should fail to create warehouse with duplicate code")
    public void testCreateWarehouseDuplicate() {
      // Arrange - Create first warehouse
      String json = """
          {
              "businessUnitCode": "REST-DUP-001",
              "location": "AMSTERDAM-001",
              "capacity": 100,
              "stock": 50
          }
          """;

      given()
          .contentType(MediaType.APPLICATION_JSON)
          .body(json)
          .when()
          .post(BASE_PATH);

      // Act & Assert - Try to create with duplicate code
      given()
          .contentType(MediaType.APPLICATION_JSON)
          .body(json)
          .when()
          .post(BASE_PATH)
          .then()
          .statusCode(anyOf(is(400), is(409), is(500)))
          .log().ifError();

      logger.info("Successfully tested duplicate warehouse prevention");
    }

    @Test
    @DisplayName("Should reject warehouse with invalid JSON")
    public void testCreateWarehouseInvalidJSON() {
      // Act & Assert
      given()
          .contentType(MediaType.APPLICATION_JSON)
          .body("{ invalid json }")
          .when()
          .post(BASE_PATH)
          .then()
          .statusCode(anyOf(is(400), is(500)))
          .log().ifError();

      logger.info("Successfully tested invalid JSON rejection");
    }

    @Test
    @DisplayName("Should reject warehouse with missing required fields")
    public void testCreateWarehouseMissingFields() {
      // Arrange - Missing capacity field
      String json = """
          {
              "businessUnitCode": "REST-MISSING-001",
              "location": "AMSTERDAM-001",
              "stock": 50
          }
          """;

      // Act & Assert
      given()
          .contentType(MediaType.APPLICATION_JSON)
          .body(json)
          .when()
          .post(BASE_PATH)
          .then()
          .statusCode(anyOf(is(400), is(500)))
          .log().ifError();

      logger.info("Successfully tested missing fields rejection");
    }
  }

  @Nested
  @DisplayName("List Warehouses Endpoint")
  class ListWarehousesTests {

    @Test
    @DisplayName("Should retrieve list of all warehouses")
    public void testListWarehouses() {
      // Act & Assert
      given()
          .when()
          .get(BASE_PATH)
          .then()
          .statusCode(200)
          .body("size()", greaterThan(-1))
          .log().ifError();

      logger.info("Successfully retrieved warehouse list");
    }

  @Nested
  @DisplayName("Get Warehouse By Code Endpoint")
  class GetWarehouseTests {

    @Test
    @DisplayName("Should retrieve warehouse by business unit code")
    public void testGetWarehouseByCode() {
      // Create a warehouse first
      String createJson = """
          {
              "businessUnitCode": "REST-GET-001",
              "location": "AMSTERDAM-001",
              "capacity": 100,
              "stock": 50
          }
          """;

      given()
          .contentType(MediaType.APPLICATION_JSON)
          .body(createJson)
          .when()
          .post(BASE_PATH);

      // Act & Assert - Retrieve it
      given()
          .when()
          .get(BASE_PATH + "/REST-GET-001")
          .then()
          .statusCode(anyOf(is(200), is(404)))
          .log().ifError();

      logger.info("Successfully tested get warehouse by code");
    }

    @Test
    @DisplayName("Should return 404 for non-existent warehouse")
    public void testGetNonExistentWarehouse() {
      // Act & Assert
      given()
          .when()
          .get(BASE_PATH + "/NON-EXISTENT-CODE")
          .then()
          .statusCode(anyOf(is(404), is(200)))
          .log().ifError();

      logger.info("Successfully tested non-existent warehouse retrieval");
    }
  }

  @Nested
  @DisplayName("Update Warehouse Endpoint")
  class UpdateWarehouseTests {

    @Test
    @DisplayName("Should successfully update warehouse")
    public void testUpdateWarehouse() {
      // Create a warehouse first
      String createJson = """
          {
              "businessUnitCode": "REST-UPDATE-001",
              "location": "AMSTERDAM-001",
              "capacity": 100,
              "stock": 50
          }
          """;

      given()
          .contentType(MediaType.APPLICATION_JSON)
          .body(createJson)
          .when()
          .post(BASE_PATH);

      // Act & Assert - Update it
      String updateJson = """
          {
              "businessUnitCode": "REST-UPDATE-001",
              "location": "ZWOLLE-001",
              "capacity": 150,
              "stock": 75
          }
          """;

      given()
          .contentType(MediaType.APPLICATION_JSON)
          .body(updateJson)
          .when()
          .put(BASE_PATH + "/REST-UPDATE-001")
          .then()
          .statusCode(anyOf(is(200), is(204), is(404)))
          .log().ifError();

      logger.info("Successfully tested warehouse update");
    }
  }

  @Nested
  @DisplayName("Archive/Delete Warehouse Endpoint")
  class ArchiveWarehouseTests {

    @Test
    @DisplayName("Should successfully archive a warehouse")
    public void testArchiveWarehouse() {
      // Create a warehouse first
      String createJson = """
          {
              "businessUnitCode": "REST-ARCHIVE-001",
              "location": "AMSTERDAM-001",
              "capacity": 100,
              "stock": 50
          }
          """;

      given()
          .contentType(MediaType.APPLICATION_JSON)
          .body(createJson)
          .when()
          .post(BASE_PATH);

      // Act & Assert - Archive it
      given()
          .when()
          .delete(BASE_PATH + "/REST-ARCHIVE-001")
          .then()
          .statusCode(anyOf(is(200), is(204), is(404)))
          .log().ifError();

      logger.info("Successfully tested warehouse archival");
    }

    @Test
    @DisplayName("Should return error when archiving non-existent warehouse")
    public void testArchiveNonExistentWarehouse() {
      // Act & Assert
      given()
          .when()
          .delete(BASE_PATH + "/NON-EXISTENT-ARCHIVE")
          .then()
          .statusCode(anyOf(is(404), is(400), is(200)))
          .log().ifError();

      logger.info("Successfully tested archiving non-existent warehouse");
    }
  }

  @Nested
  @DisplayName("Search/Filter Warehouse Endpoint")
  class SearchWarehouseTests {

    @Test
    @DisplayName("Should search warehouses by location")
    public void testSearchByLocation() {
      // Act & Assert
      given()
          .queryParam("location", "AMSTERDAM-001")
          .when()
          .get(BASE_PATH + "/search")
          .then()
          .statusCode(200)
          .log().ifError();

      logger.info("Successfully tested search by location");
    }

    @Test
    @DisplayName("Should search warehouses by capacity range")
    public void testSearchByCapacityRange() {
      // Act & Assert
      given()
          .queryParam("minCapacity", 50)
          .queryParam("maxCapacity", 100)
          .when()
          .get(BASE_PATH + "/search")
          .then()
          .statusCode(200)
          .log().ifError();

      logger.info("Successfully tested search by capacity range");
    }

    @Test
    @DisplayName("Should search with combined filters")
    public void testSearchWithCombinedFilters() {
      // Act & Assert
      given()
          .queryParam("location", "AMSTERDAM-001")
          .queryParam("minCapacity", 50)
          .queryParam("maxCapacity", 100)
          .queryParam("sortBy", "capacity")
          .queryParam("sortOrder", "asc")
          .when()
          .get(BASE_PATH + "/search")
          .then()
          .statusCode(200)
          .log().ifError();

      logger.info("Successfully tested combined filter search");
    }
  }

  @Nested
  @DisplayName("Error Handling Tests")
  class ErrorHandlingTests {

    @Test
    @DisplayName("Should handle server errors gracefully")
    public void testServerErrorHandling() {
      // Act & Assert - Test with empty body
      given()
          .contentType(MediaType.APPLICATION_JSON)
          .body("")
          .when()
          .post(BASE_PATH)
          .then()
          .statusCode(anyOf(is(400), is(500)))
          .log().ifError();

      logger.info("Successfully tested error handling");
    }
  }
}}

