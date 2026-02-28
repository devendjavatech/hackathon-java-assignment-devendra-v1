package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.InOrder;
import static org.mockito.Mockito.inOrder;



/**
 * Comprehensive JUnit test suite for ReplaceWarehouseUseCase.
 *
 * Testing Strategy:
 * - Positive test cases: valid warehouse replacement
 * - Negative test cases: non-existent warehouses, archived warehouses, invalid locations, capacity/stock validation
 * - Edge cases: boundary conditions, data preservation
 * - Uses Mockito for dependency injection and mocking
 *
 * Code Coverage: Targets 100% line coverage for ReplaceWarehouseUseCase
 *
 * @author Test Author
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ReplaceWarehouseUseCase")
public class ReplaceWarehouseUseCaseTest {

    private static final Logger logger = LoggerFactory.getLogger(ReplaceWarehouseUseCaseTest.class);

    @Mock
    private WarehouseStore warehouseStore;

    @Mock
    private LocationResolver locationResolver;

    private ReplaceWarehouseUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new ReplaceWarehouseUseCase(warehouseStore, locationResolver);
        logger.info("Test setup completed for ReplaceWarehouseUseCase");
    }


    @DisplayName("Positive Test Cases")
    class PositiveTestCases {

        @Test
        @DisplayName("Should replace warehouse successfully with all new values")
        void testReplaceWarehouseSuccessfully() {
            // Arrange
            Warehouse existingWarehouse = new Warehouse();
            existingWarehouse.businessUnitCode = "REPLACE-001";
            existingWarehouse.location = "AMSTERDAM-001";
            existingWarehouse.capacity = 50;
            existingWarehouse.stock = 10;
            existingWarehouse.createdAt = LocalDateTime.now().minusDays(1);

            Warehouse newWarehouse = WarehouseTestFactory.defaultWarehouse()
                    .withBusinessUnitCode("REPLACE-001")
                    .withLocation("ZWOLLE-001")
                    .withCapacity(100)
                    .withStock(50)
                    .build();

            Location newLocation = new Location("ZWOLLE-001", 100, 150);

            when(warehouseStore.findByBusinessUnitCode("REPLACE-001")).thenReturn(existingWarehouse);
            when(locationResolver.resolveByIdentifier("ZWOLLE-001")).thenReturn(newLocation);

            // Act
            useCase.replace(newWarehouse);

            // Assert
            assertThat(existingWarehouse.location).isEqualTo("ZWOLLE-001");
            assertThat(existingWarehouse.capacity).isEqualTo(100);
            assertThat(existingWarehouse.stock).isEqualTo(50);
            verify(warehouseStore).findByBusinessUnitCode("REPLACE-001");
            verify(locationResolver).resolveByIdentifier("ZWOLLE-001");
            verify(warehouseStore).update(existingWarehouse);
            logger.info("Successfully replaced warehouse: {}", existingWarehouse.businessUnitCode);
        }

        @Test
        @DisplayName("Should replace warehouse with same location")
        void testReplaceWarehouseWithSameLocation() {
            // Arrange
            Warehouse existingWarehouse = new Warehouse();
            existingWarehouse.businessUnitCode = "REPLACE-SAME-LOC-001";
            existingWarehouse.location = "AMSTERDAM-001";
            existingWarehouse.capacity = 50;
            existingWarehouse.stock = 10;

            Warehouse newWarehouse = new Warehouse();
            newWarehouse.businessUnitCode = "REPLACE-SAME-LOC-001";
            newWarehouse.location = "AMSTERDAM-001";
            newWarehouse.capacity = 75;
            newWarehouse.stock = 40;

            Location location = new Location("AMSTERDAM-001", 100, 100);

            when(warehouseStore.findByBusinessUnitCode("REPLACE-SAME-LOC-001")).thenReturn(existingWarehouse);
            when(locationResolver.resolveByIdentifier("AMSTERDAM-001")).thenReturn(location);

            // Act
            useCase.replace(newWarehouse);

            // Assert
            assertThat(existingWarehouse.location).isEqualTo("AMSTERDAM-001");
            assertThat(existingWarehouse.capacity).isEqualTo(75);
            verify(warehouseStore).update(existingWarehouse);
        }

        @Test
        @DisplayName("Should preserve createdAt timestamp during replacement")
        void testPreserveCreatedAtTimestamp() {
            // Arrange
            LocalDateTime originalCreatedAt = LocalDateTime.now().minusDays(1);
            Warehouse existingWarehouse = new Warehouse();
            existingWarehouse.businessUnitCode = "PRESERVE-CREATED-001";
            existingWarehouse.createdAt = originalCreatedAt;
            existingWarehouse.location = "AMSTERDAM-001";
            existingWarehouse.capacity = 50;
            existingWarehouse.stock = 10;

            Warehouse newWarehouse = new Warehouse();
            newWarehouse.businessUnitCode = "PRESERVE-CREATED-001";
            newWarehouse.location = "ZWOLLE-001";
            newWarehouse.capacity = 100;
            newWarehouse.stock = 50;

            Location newLocation = new Location("ZWOLLE-001", 100, 150);

            when(warehouseStore.findByBusinessUnitCode("PRESERVE-CREATED-001")).thenReturn(existingWarehouse);
            when(locationResolver.resolveByIdentifier("ZWOLLE-001")).thenReturn(newLocation);

            // Act
            useCase.replace(newWarehouse);

            // Assert
            assertThat(existingWarehouse.createdAt).isEqualTo(originalCreatedAt);
        }

        @Test
        @DisplayName("Should not set archivedAt during replacement")
        void testArchivedAtNotSetDuringReplacement() {
            // Arrange
            Warehouse existingWarehouse = new Warehouse();
            existingWarehouse.businessUnitCode = "NO-ARCHIVE-001";
            existingWarehouse.archivedAt = null;
            existingWarehouse.location = "AMSTERDAM-001";
            existingWarehouse.capacity = 50;
            existingWarehouse.stock = 10;

            Warehouse newWarehouse = new Warehouse();
            newWarehouse.businessUnitCode = "NO-ARCHIVE-001";
            newWarehouse.location = "ZWOLLE-001";
            newWarehouse.capacity = 100;
            newWarehouse.stock = 50;

            Location newLocation = new Location("ZWOLLE-001", 100, 150);

            when(warehouseStore.findByBusinessUnitCode("NO-ARCHIVE-001")).thenReturn(existingWarehouse);
            when(locationResolver.resolveByIdentifier("ZWOLLE-001")).thenReturn(newLocation);

            // Act
            useCase.replace(newWarehouse);

            // Assert
            assertThat(existingWarehouse.archivedAt).isNull();
        }
    }


    @DisplayName("Negative Test Cases - Non-Existent Warehouse")
    class NonExistentWarehouseTests {

        @Test
        @DisplayName("Should fail when warehouse does not exist")
        void testReplaceNonExistentWarehouse() {
            // Arrange
            Warehouse newWarehouse = new Warehouse();
            newWarehouse.businessUnitCode = "NON-EXISTENT-001";
            newWarehouse.location = "AMSTERDAM-001";
            newWarehouse.capacity = 50;
            newWarehouse.stock = 25;

            when(warehouseStore.findByBusinessUnitCode("NON-EXISTENT-001")).thenReturn(null);

            // Act & Assert
            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
                useCase.replace(newWarehouse);
            });

            assertThat(exception.getMessage())
                    .contains("does not exist")
                    .contains("NON-EXISTENT-001");

            verify(warehouseStore).findByBusinessUnitCode("NON-EXISTENT-001");
            verify(locationResolver, never()).resolveByIdentifier(anyString());
            verify(warehouseStore, never()).update(any());
        }
    }


    @DisplayName("Negative Test Cases - Archived Warehouse")
    class ArchivedWarehouseTests {

        @Test
        @DisplayName("Should fail when warehouse is archived")
        void testReplaceArchivedWarehouse() {
            // Arrange
            Warehouse existingWarehouse = new Warehouse();
            existingWarehouse.businessUnitCode = "ARCHIVED-001";
            existingWarehouse.archivedAt = LocalDateTime.now().minusDays(1);

            Warehouse newWarehouse = new Warehouse();
            newWarehouse.businessUnitCode = "ARCHIVED-001";
            newWarehouse.location = "AMSTERDAM-001";
            newWarehouse.capacity = 50;
            newWarehouse.stock = 25;

            when(warehouseStore.findByBusinessUnitCode("ARCHIVED-001")).thenReturn(existingWarehouse);

            // Act & Assert
            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
                useCase.replace(newWarehouse);
            });

            assertThat(exception.getMessage())
                    .contains("archived")
                    .contains("ARCHIVED-001");

            verify(warehouseStore).findByBusinessUnitCode("ARCHIVED-001");
            verify(locationResolver, never()).resolveByIdentifier(anyString());
            verify(warehouseStore, never()).update(any());
            logger.info("Replace attempt prevented for archived warehouse: {}", existingWarehouse.businessUnitCode);
        }
    }


    @DisplayName("Negative Test Cases - Invalid Location")
    class InvalidLocationTests {

        @Test
        @DisplayName("Should fail when new location does not exist")
        void testReplaceWarehouseWithInvalidLocation() {
            // Arrange
            Warehouse existingWarehouse = new Warehouse();
            existingWarehouse.businessUnitCode = "INVALID-LOC-001";
            existingWarehouse.location = "AMSTERDAM-001";
            existingWarehouse.capacity = 50;
            existingWarehouse.stock = 10;

            Warehouse newWarehouse = new Warehouse();
            newWarehouse.businessUnitCode = "INVALID-LOC-001";
            newWarehouse.location = "NONEXISTENT-001";
            newWarehouse.capacity = 100;
            newWarehouse.stock = 50;

            when(warehouseStore.findByBusinessUnitCode("INVALID-LOC-001")).thenReturn(existingWarehouse);
            when(locationResolver.resolveByIdentifier("NONEXISTENT-001")).thenReturn(null);

            // Act & Assert
            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
                useCase.replace(newWarehouse);
            });

            assertThat(exception.getMessage())
                    .contains("not valid")
                    .contains("NONEXISTENT-001");

            verify(warehouseStore, never()).update(any());
        }
    }


    @DisplayName("Negative Test Cases - Capacity Validation")
    class CapacityValidationTests {

        @ParameterizedTest
        @MethodSource("provideCapacityExceedsLocationMaxScenarios")
        @DisplayName("Should fail when new capacity exceeds location max capacity")
        void testReplaceWarehouseCapacityExceedsLocationMax(int newCapacity, int locationMaxCapacity) {
            // Arrange
            Warehouse existingWarehouse = new Warehouse();
            existingWarehouse.businessUnitCode = "EXCEED-CAP-001";
            existingWarehouse.location = "AMSTERDAM-001";
            existingWarehouse.capacity = 50;
            existingWarehouse.stock = 10;

            Warehouse newWarehouse = new Warehouse();
            newWarehouse.businessUnitCode = "EXCEED-CAP-001";
            newWarehouse.location = "ZWOLLE-001";
            newWarehouse.capacity = newCapacity;
            newWarehouse.stock = 10;

            Location newLocation = new Location("ZWOLLE-001", 100, locationMaxCapacity);

            when(warehouseStore.findByBusinessUnitCode("EXCEED-CAP-001")).thenReturn(existingWarehouse);
            when(locationResolver.resolveByIdentifier("ZWOLLE-001")).thenReturn(newLocation);

            // Act & Assert
            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
                useCase.replace(newWarehouse);
            });

            assertThat(exception.getMessage())
                    .contains("exceeds location max capacity")
                    .contains(String.valueOf(newCapacity))
                    .contains(String.valueOf(locationMaxCapacity));

            verify(warehouseStore, never()).update(any());
        }

        private static Stream<Arguments> provideCapacityExceedsLocationMaxScenarios() {
            return Stream.of(
                    Arguments.of(101, 100),
                    Arguments.of(150, 100),
                    Arguments.of(1000, 100)
            );
        }

        @Test
        @DisplayName("Should succeed when new capacity equals location max capacity")
        void testReplaceWarehouseCapacityEqualsLocationMax() {
            // Arrange
            Warehouse existingWarehouse = new Warehouse();
            existingWarehouse.businessUnitCode = "EQUAL-CAP-001";
            existingWarehouse.location = "AMSTERDAM-001";
            existingWarehouse.capacity = 50;
            existingWarehouse.stock = 10;

            Warehouse newWarehouse = new Warehouse();
            newWarehouse.businessUnitCode = "EQUAL-CAP-001";
            newWarehouse.location = "ZWOLLE-001";
            newWarehouse.capacity = 100;
            newWarehouse.stock = 50;

            Location newLocation = new Location("ZWOLLE-001", 100, 100);

            when(warehouseStore.findByBusinessUnitCode("EQUAL-CAP-001")).thenReturn(existingWarehouse);
            when(locationResolver.resolveByIdentifier("ZWOLLE-001")).thenReturn(newLocation);

            // Act
            useCase.replace(newWarehouse);

            // Assert
            verify(warehouseStore).update(existingWarehouse);
        }
    }


    @DisplayName("Negative Test Cases - Stock Validation")
    class StockValidationTests {

        @ParameterizedTest
        @MethodSource("provideStockExceedsCapacityScenarios")
        @DisplayName("Should fail when new stock exceeds new capacity")
        void testReplaceWarehouseStockExceedsCapacity(int newStock, int newCapacity) {
            // Arrange
            Warehouse existingWarehouse = new Warehouse();
            existingWarehouse.businessUnitCode = "EXCEED-STOCK-001";
            existingWarehouse.location = "AMSTERDAM-001";
            existingWarehouse.capacity = 50;
            existingWarehouse.stock = 10;

            Warehouse newWarehouse = new Warehouse();
            newWarehouse.businessUnitCode = "EXCEED-STOCK-001";
            newWarehouse.location = "ZWOLLE-001";
            newWarehouse.capacity = newCapacity;
            newWarehouse.stock = newStock;

            Location newLocation = new Location("ZWOLLE-001", 100, 200);

            when(warehouseStore.findByBusinessUnitCode("EXCEED-STOCK-001")).thenReturn(existingWarehouse);
            when(locationResolver.resolveByIdentifier("ZWOLLE-001")).thenReturn(newLocation);

            // Act & Assert
            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
                useCase.replace(newWarehouse);
            });

            assertThat(exception.getMessage())
                    .contains("exceeds warehouse capacity")
                    .contains(String.valueOf(newStock))
                    .contains(String.valueOf(newCapacity));

            verify(warehouseStore, never()).update(any());
        }

        private static Stream<Arguments> provideStockExceedsCapacityScenarios() {
            return Stream.of(
                    Arguments.of(51, 50),
                    Arguments.of(100, 50),
                    Arguments.of(1000, 100)
            );
        }
    }


    @DisplayName("Edge Cases and Validation Order")
    class EdgeCaseTests {

        @Test
        @DisplayName("Should validate existence before archive status")
        void testValidationOrderExistenceThenArchive() {
            // Arrange
            Warehouse newWarehouse = new Warehouse();
            newWarehouse.businessUnitCode = "ORDER-001";
            newWarehouse.location = "AMSTERDAM-001";
            newWarehouse.capacity = 50;
            newWarehouse.stock = 25;

            when(warehouseStore.findByBusinessUnitCode("ORDER-001")).thenReturn(null);

            // Act & Assert
            assertThrows(IllegalArgumentException.class, () -> {
                useCase.replace(newWarehouse);
            });

            verify(locationResolver, never()).resolveByIdentifier(anyString());
        }

        @Test
        @DisplayName("Should validate archive status before location validation")
        void testValidationOrderArchiveThenLocation() {
            // Arrange
            Warehouse existingWarehouse = new Warehouse();
            existingWarehouse.businessUnitCode = "ARCHIVE-FIRST-001";
            existingWarehouse.archivedAt = LocalDateTime.now();

            Warehouse newWarehouse = new Warehouse();
            newWarehouse.businessUnitCode = "ARCHIVE-FIRST-001";
            newWarehouse.location = "NONEXISTENT-001";
            newWarehouse.capacity = 50;
            newWarehouse.stock = 25;

            when(warehouseStore.findByBusinessUnitCode("ARCHIVE-FIRST-001")).thenReturn(existingWarehouse);

            // Act & Assert
            assertThrows(IllegalArgumentException.class, () -> {
                useCase.replace(newWarehouse);
            });

            verify(locationResolver, never()).resolveByIdentifier(anyString());
        }

        @Test
        @DisplayName("Should call update with modified existing warehouse")
        void testUpdateCalledWithModifiedWarehouse() {
            // Arrange
            Warehouse existingWarehouse = new Warehouse();
            existingWarehouse.businessUnitCode = "UPDATE-TEST-001";
            existingWarehouse.location = "AMSTERDAM-001";
            existingWarehouse.capacity = 50;
            existingWarehouse.stock = 10;

            Warehouse newWarehouse = new Warehouse();
            newWarehouse.businessUnitCode = "UPDATE-TEST-001";
            newWarehouse.location = "ZWOLLE-001";
            newWarehouse.capacity = 100;
            newWarehouse.stock = 50;

            Location newLocation = new Location("ZWOLLE-001", 100, 150);

            when(warehouseStore.findByBusinessUnitCode("UPDATE-TEST-001")).thenReturn(existingWarehouse);
            when(locationResolver.resolveByIdentifier("ZWOLLE-001")).thenReturn(newLocation);

            // Act
            useCase.replace(newWarehouse);

            // Assert
            assertThat(existingWarehouse.location).isEqualTo("ZWOLLE-001");
            assertThat(existingWarehouse.capacity).isEqualTo(100);
            assertThat(existingWarehouse.stock).isEqualTo(50);
            verify(warehouseStore).update(existingWarehouse);
        }
    }
}
