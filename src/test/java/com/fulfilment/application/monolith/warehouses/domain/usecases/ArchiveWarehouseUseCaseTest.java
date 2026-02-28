package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.InOrder;
import static org.mockito.Mockito.inOrder;



/**
 * Comprehensive JUnit test suite for ArchiveWarehouseUseCase.
 *
 * Testing Strategy:
 * - Positive test cases: valid warehouse archival
 * - Negative test cases: non-existent warehouses, already archived warehouses
 * - Edge cases: timestamp validation, state verification
 * - Uses Mockito for dependency injection and mocking
 *
 * Code Coverage: Targets 100% line coverage for ArchiveWarehouseUseCase
 *
 * @author Test Author
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ArchiveWarehouseUseCase")
public class ArchiveWarehouseUseCaseTest {

    private static final Logger logger = LoggerFactory.getLogger(ArchiveWarehouseUseCaseTest.class);

    @Mock
    private WarehouseStore warehouseStore;

    private ArchiveWarehouseUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new ArchiveWarehouseUseCase(warehouseStore);
        logger.info("Test setup completed for ArchiveWarehouseUseCase");
    }


    @DisplayName("Positive Test Cases")
    class PositiveTestCases {

        @Test
        @DisplayName("Should archive warehouse successfully")
        void testArchiveWarehouseSuccessfully() {
            // Arrange
            Warehouse warehouse = new Warehouse();
            warehouse.businessUnitCode = "ARCHIVE-001";
            warehouse.location = "AMSTERDAM-001";
            warehouse.capacity = 50;
            warehouse.stock = 10;
            warehouse.createdAt = LocalDateTime.now();
            warehouse.archivedAt = null;

            when(warehouseStore.findByBusinessUnitCode("ARCHIVE-001")).thenReturn(warehouse);

            // Act
            useCase.archive(warehouse);

            // Assert
            assertThat(warehouse.archivedAt).isNotNull();
            verify(warehouseStore).findByBusinessUnitCode("ARCHIVE-001");
            verify(warehouseStore).update(warehouse);
            logger.info("Successfully archived warehouse: {}", warehouse.businessUnitCode);
        }

        @Test
        @DisplayName("Should set archivedAt timestamp to current time")
        void testArchivedAtTimestampIsSet() {
            // Arrange
            Warehouse warehouse = new Warehouse();
            warehouse.businessUnitCode = "TIMESTAMP-001";
            LocalDateTime beforeArchive = LocalDateTime.now();

            when(warehouseStore.findByBusinessUnitCode("TIMESTAMP-001")).thenReturn(warehouse);

            // Act
            useCase.archive(warehouse);

            // Assert
            LocalDateTime afterArchive = LocalDateTime.now();
            assertThat(warehouse.archivedAt)
                    .isNotNull()
                    .isAfterOrEqualTo(beforeArchive)
                    .isBeforeOrEqualTo(afterArchive);
        }

        @Test
        @DisplayName("Should preserve warehouse data after archival")
        void testWarehouseDataPreservedAfterArchive() {
            // Arrange
            Warehouse warehouse = new Warehouse();
            warehouse.businessUnitCode = "PRESERVE-001";
            warehouse.location = "AMSTERDAM-001";
            warehouse.capacity = 100;
            warehouse.stock = 50;
            warehouse.createdAt = LocalDateTime.now().minusDays(1);

            when(warehouseStore.findByBusinessUnitCode("PRESERVE-001")).thenReturn(warehouse);

            // Act
            useCase.archive(warehouse);

            // Assert
            assertThat(warehouse.businessUnitCode).isEqualTo("PRESERVE-001");
            assertThat(warehouse.location).isEqualTo("AMSTERDAM-001");
            assertThat(warehouse.capacity).isEqualTo(100);
            assertThat(warehouse.stock).isEqualTo(50);
            assertThat(warehouse.createdAt).isNotNull();
        }
    }


    @DisplayName("Negative Test Cases - Non-Existent Warehouse")
    class NonExistentWarehouseTests {

        @Test
        @DisplayName("Should fail when warehouse does not exist")
        void testArchiveNonExistentWarehouse() {
            // Arrange
            Warehouse warehouse = new Warehouse();
            warehouse.businessUnitCode = "NON-EXISTENT-001";

            when(warehouseStore.findByBusinessUnitCode("NON-EXISTENT-001")).thenReturn(null);

            // Act & Assert
            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
                useCase.archive(warehouse);
            });

            assertThat(exception.getMessage())
                    .contains("does not exist")
                    .contains("NON-EXISTENT-001");

            verify(warehouseStore).findByBusinessUnitCode("NON-EXISTENT-001");
            verify(warehouseStore, never()).update(any());
            logger.warn("Archive attempt prevented for non-existent warehouse: {}", warehouse.businessUnitCode);
        }

        @Test
        @DisplayName("Should fail with descriptive message when warehouse not found")
        void testArchiveNonExistentWarehouseErrorMessage() {
            // Arrange
            Warehouse warehouse = new Warehouse();
            warehouse.businessUnitCode = "ERROR-MSG-001";

            when(warehouseStore.findByBusinessUnitCode("ERROR-MSG-001")).thenReturn(null);

            // Act & Assert
            Exception exception = assertThrows(IllegalArgumentException.class, () -> {
                useCase.archive(warehouse);
            });

            assertThat(exception)
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("ERROR-MSG-001")
                    .hasMessageContaining("does not exist");
        }
    }


    @DisplayName("Negative Test Cases - Already Archived Warehouse")
    class AlreadyArchivedWarehouseTests {

        @Test
        @DisplayName("Should fail when warehouse is already archived")
        void testArchiveAlreadyArchivedWarehouse() {
            // Arrange
            Warehouse warehouse = new Warehouse();
            warehouse.businessUnitCode = "ALREADY-ARCHIVED-001";
            warehouse.archivedAt = LocalDateTime.now().minusDays(1);

            when(warehouseStore.findByBusinessUnitCode("ALREADY-ARCHIVED-001")).thenReturn(warehouse);

            // Act & Assert
            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
                useCase.archive(warehouse);
            });

            assertThat(exception.getMessage())
                    .contains("already archived")
                    .contains("ALREADY-ARCHIVED-001");

            verify(warehouseStore).findByBusinessUnitCode("ALREADY-ARCHIVED-001");
            verify(warehouseStore, never()).update(any());
            logger.info("Archive attempt prevented for already-archived warehouse: {}", warehouse.businessUnitCode);
        }

        @Test
        @DisplayName("Should not modify archivedAt when warehouse is already archived")
        void testArchivedAtNotModifiedForAlreadyArchivedWarehouse() {
            // Arrange
            LocalDateTime originalArchiveTime = LocalDateTime.now().minusHours(1);
            Warehouse warehouse = new Warehouse();
            warehouse.businessUnitCode = "PRESERVE-ARCHIVE-TIME-001";
            warehouse.archivedAt = originalArchiveTime;

            when(warehouseStore.findByBusinessUnitCode("PRESERVE-ARCHIVE-TIME-001")).thenReturn(warehouse);

            // Act & Assert
            assertThrows(IllegalArgumentException.class, () -> {
                useCase.archive(warehouse);
            });

            assertThat(warehouse.archivedAt).isEqualTo(originalArchiveTime);
        }
    }


    @DisplayName("Edge Cases and Validation Tests")
    class EdgeCaseTests {

        @Test
        @DisplayName("Should call validation methods in correct order")
        void testValidationOrderSequence() {
            // Arrange
            Warehouse warehouse = new Warehouse();
            warehouse.businessUnitCode = "ORDER-001";

            when(warehouseStore.findByBusinessUnitCode("ORDER-001")).thenReturn(warehouse);

            // Act
            useCase.archive(warehouse);

            // Assert - Verify order of method calls
            InOrder inOrder = inOrder(warehouseStore, warehouseStore);
            inOrder.verify(warehouseStore).findByBusinessUnitCode("ORDER-001");
            inOrder.verify(warehouseStore).update(warehouse);
        }

        @Test
        @DisplayName("Should update warehouse in store after archiving")
        void testWarehouseUpdatedInStore() {
            // Arrange
            Warehouse warehouse = new Warehouse();
            warehouse.businessUnitCode = "UPDATE-001";

            when(warehouseStore.findByBusinessUnitCode("UPDATE-001")).thenReturn(warehouse);

            // Act
            useCase.archive(warehouse);

            // Assert
            verify(warehouseStore).update(warehouse);
        }

        @Test
        @DisplayName("Should handle null archivedAt before archival")
        void testNullArchivedAtBeforeArchival() {
            // Arrange
            Warehouse warehouse = new Warehouse();
            warehouse.businessUnitCode = "NULL-ARCHIVED-001";
            warehouse.archivedAt = null;

            when(warehouseStore.findByBusinessUnitCode("NULL-ARCHIVED-001")).thenReturn(warehouse);

            // Act
            useCase.archive(warehouse);

            // Assert
            assertThat(warehouse.archivedAt).isNotNull();
            verify(warehouseStore).update(warehouse);
        }
    }


    @DisplayName("Error Handling and Exception Tests")
    class ExceptionHandlingTests {

        @Test
        @DisplayName("Should throw IllegalArgumentException for non-existent warehouse")
        void testExceptionTypeForNonExistentWarehouse() {
            // Arrange
            Warehouse warehouse = new Warehouse();
            warehouse.businessUnitCode = "EXCEPTION-TEST-001";

            when(warehouseStore.findByBusinessUnitCode("EXCEPTION-TEST-001")).thenReturn(null);

            // Act & Assert
            assertThrows(IllegalArgumentException.class, () -> {
                useCase.archive(warehouse);
            });
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException for already archived warehouse")
        void testExceptionTypeForAlreadyArchived() {
            // Arrange
            Warehouse warehouse = new Warehouse();
            warehouse.businessUnitCode = "EXCEPTION-ARCHIVE-001";
            warehouse.archivedAt = LocalDateTime.now();

            when(warehouseStore.findByBusinessUnitCode("EXCEPTION-ARCHIVE-001")).thenReturn(warehouse);

            // Act & Assert
            assertThrows(IllegalArgumentException.class, () -> {
                useCase.archive(warehouse);
            });
        }

        @Test
        @DisplayName("Should not call update when validation fails")
        void testNoUpdateOnValidationFailure() {
            // Arrange
            Warehouse warehouse = new Warehouse();
            warehouse.businessUnitCode = "NO-UPDATE-001";
            warehouse.archivedAt = LocalDateTime.now();

            when(warehouseStore.findByBusinessUnitCode("NO-UPDATE-001")).thenReturn(warehouse);

            // Act & Assert
            assertThrows(IllegalArgumentException.class, () -> {
                useCase.archive(warehouse);
            });

            verify(warehouseStore, never()).update(any());
        }
    }
}
