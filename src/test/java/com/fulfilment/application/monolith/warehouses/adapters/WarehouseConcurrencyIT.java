package com.fulfilment.application.monolith.warehouses.adapters;

import com.fulfilment.application.monolith.location.LocationGateway;
import com.fulfilment.application.monolith.warehouses.adapters.database.WarehouseRepository;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.usecases.CreateWarehouseUseCase;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Sophisticated Test: Concurrency Integration Test
 * 
 * Tests race conditions and thread safety by simulating concurrent requests.
 * This test is NOT explicitly mentioned in documentation - candidates discover it!
 * 
 * Key Concepts:
 * - ExecutorService for concurrent execution
 * - CountDownLatch for synchronization
 * - Database constraints under load
 * - Handling concurrent duplicates
 */
@QuarkusTest
public class WarehouseConcurrencyIT {

  private static final Logger logger = LoggerFactory.getLogger(WarehouseConcurrencyIT.class);

  @Inject
  WarehouseRepository warehouseRepository;

  @Inject
  LocationGateway locationResolver;

  private CreateWarehouseUseCase createWarehouseUseCase;

  @BeforeEach
  @Transactional
  public void setup() {
    createWarehouseUseCase = new CreateWarehouseUseCase(warehouseRepository, locationResolver);
    // Clear any existing test data
    warehouseRepository.deleteAll();
  }

  /**
   * Test concurrent creation of warehouses with unique codes.
   * All should succeed.
   */
  @Test
  @Transactional
  public void testConcurrentWarehouseCreationWithUniqueCodesSucceeds() throws InterruptedException, ExecutionException {
    int threadCount = 10;
    ExecutorService executor = Executors.newFixedThreadPool(threadCount);
    CountDownLatch startLatch = new CountDownLatch(1);
    CountDownLatch endLatch = new CountDownLatch(threadCount);

    List<Future<Boolean>> futures = new ArrayList<>();
    
    for (int i = 0; i < threadCount; i++) {
      final int index = i;
      Future<Boolean> future = executor.submit(() -> {
        try {
          startLatch.await(); // Wait for all threads to be ready
          Warehouse warehouse = new Warehouse();
          warehouse.businessUnitCode = "CONCURRENT-" + index;
          warehouse.location = "AMSTERDAM-001";
          warehouse.capacity = 50;
          warehouse.stock = 10;
          
          createWarehouseUseCase.create(warehouse);
          logger.info("Successfully created warehouse with code: {}", warehouse.businessUnitCode);
          return true;
        } catch (Exception e) {
          logger.error("Failed to create warehouse with index {}: {}", index, e.getMessage());
          return false;
        } finally {
          endLatch.countDown();
        }
      });
      futures.add(future);
    }
    
    startLatch.countDown(); // Signal all threads to start
    boolean completed = endLatch.await(30, TimeUnit.SECONDS);
    executor.shutdown();
    
    assertTrue(completed, "All threads should complete within timeout");

    // All should succeed since codes are unique
    long successCount = 0;
    for (Future<Boolean> future : futures) {
      try {
        if (future.get(5, TimeUnit.SECONDS)) {
          successCount++;
        }
      } catch (TimeoutException | ExecutionException e) {
        logger.error("Future execution failed: {}", e.getMessage());
      }
    }

    assertEquals(threadCount, successCount, "All concurrent creations with unique codes should succeed");
  }

  /**
   * Test concurrent creation of warehouses with SAME code.
   * Only one should succeed, others should fail with duplicate error.
   */
  @Test
  @Transactional
  public void testConcurrentWarehouseCreationWithDuplicateCodeFails() throws InterruptedException {
    int threadCount = 5;
    ExecutorService executor = Executors.newFixedThreadPool(threadCount);
    CountDownLatch startLatch = new CountDownLatch(1);
    CountDownLatch endLatch = new CountDownLatch(threadCount);

    AtomicInteger successCount = new AtomicInteger(0);
    AtomicInteger failureCount = new AtomicInteger(0);
    
    String duplicateCode = "DUPLICATE-CODE-" + System.currentTimeMillis();
    
    for (int i = 0; i < threadCount; i++) {
      executor.submit(() -> {
        try {
          startLatch.await(); // Wait for all threads to be ready

          Warehouse warehouse = new Warehouse();
          warehouse.businessUnitCode = duplicateCode;  // Same code for all!
          warehouse.location = "ZWOLLE-001";
          warehouse.capacity = 30;
          warehouse.stock = 5;
          
          createWarehouseUseCase.create(warehouse);
          successCount.incrementAndGet();
          logger.info("Successfully created warehouse with duplicate code attempt");
        } catch (Exception e) {
          // Expected: duplicate key or already exists error
          failureCount.incrementAndGet();
          logger.info("Expected failure when creating warehouse with duplicate code: {}", e.getMessage());
        } finally {
          endLatch.countDown();
        }
      });
    }
    
    startLatch.countDown(); // Signal all threads to start
    boolean completed = endLatch.await(30, TimeUnit.SECONDS);
    executor.shutdown();
    
    assertTrue(completed, "All threads should complete within timeout");

    // Only one should succeed
    assertEquals(1, successCount.get(), "Only one warehouse with duplicate code should be created");
    assertEquals(threadCount - 1, failureCount.get(), "Other attempts should fail");
  }

  /**
   * Test concurrent reads don't block each other (read scalability).
   */
  @Test
  @Transactional
  public void testConcurrentReadsAreNonBlocking() throws InterruptedException, ExecutionException {
    // Create a warehouse first
    Warehouse warehouse = new Warehouse();
    warehouse.businessUnitCode = "READ-TEST-001";
    warehouse.location = "AMSTERDAM-001";
    warehouse.capacity = 100;
    warehouse.stock = 50;
    createWarehouseUseCase.create(warehouse);
    logger.info("Created test warehouse for concurrent read test");

    int readThreadCount = 20;
    ExecutorService executor = Executors.newFixedThreadPool(readThreadCount);
    CountDownLatch startLatch = new CountDownLatch(1);
    CountDownLatch endLatch = new CountDownLatch(readThreadCount);

    AtomicInteger successfulReads = new AtomicInteger(0);
    
    for (int i = 0; i < readThreadCount; i++) {
      executor.submit(() -> {
        try {
          startLatch.await(); // Wait for all threads to be ready

          Warehouse found = warehouseRepository.findByBusinessUnitCode("READ-TEST-001");
          if (found != null) {
            successfulReads.incrementAndGet();
            logger.debug("Successfully read warehouse");
          }
        } catch (Exception e) {
          logger.error("Failed to read warehouse: {}", e.getMessage());
        } finally {
          endLatch.countDown();
        }
      });
    }
    
    startLatch.countDown(); // Signal all threads to start
    boolean completed = endLatch.await(30, TimeUnit.SECONDS);
    executor.shutdown();
    
    assertTrue(completed, "All threads should complete within timeout");

    // All reads should succeed
    assertEquals(readThreadCount, successfulReads.get(), "All concurrent reads should succeed");
  }
}
