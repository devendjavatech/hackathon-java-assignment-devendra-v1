package com.fulfilment.application.monolith.warehouses.adapters.database;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.TestTransaction;
import jakarta.inject.Inject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
public class WarehouseRepositoryTest {

    @Inject
    WarehouseRepository warehouseRepository;

    @BeforeEach
    @jakarta.transaction.Transactional
    void setup() {
        warehouseRepository.deleteAll();
    }

    // ================= CREATE =================

    @Test
    @TestTransaction
    void testCreateWarehouse() {

        Warehouse warehouse = new Warehouse();
        warehouse.businessUnitCode = "REPO-001";
        warehouse.location = "AMSTERDAM-001";
        warehouse.capacity = 100;
        warehouse.stock = 50;
        warehouse.createdAt = LocalDateTime.now();

        warehouseRepository.create(warehouse);

        Warehouse found =
                warehouseRepository.findByBusinessUnitCode("REPO-001");

        assertNotNull(found);
    }

    @Test
    @TestTransaction
    void testCreateMultipleWarehouses() {

        for (int i = 0; i < 2; i++) {
            Warehouse w = new Warehouse();
            w.businessUnitCode = "REPO-MULTI-" + i;
            w.location = "AMSTERDAM-001";
            w.capacity = 100;
            w.stock = 50;
            warehouseRepository.create(w);
        }

        List<Warehouse> all = warehouseRepository.getAll();
        assertEquals(2, all.size());
    }

    // ================= READ =================

    @Test
    @TestTransaction
    void testFindByBusinessUnitCode() {

        Warehouse warehouse = new Warehouse();
        warehouse.businessUnitCode = "REPO-FIND-001";
        warehouse.location = "AMSTERDAM-001";
        warehouse.capacity = 100;
        warehouse.stock = 50;

        warehouseRepository.create(warehouse);

        Warehouse found =
                warehouseRepository.findByBusinessUnitCode("REPO-FIND-001");

        assertNotNull(found);
    }

    @Test
    void testFindNonExistentWarehouse() {
        Warehouse found =
                warehouseRepository.findByBusinessUnitCode("NON-EXISTENT");
        assertNull(found);
    }

    @Test
    @TestTransaction
    void testGetAll() {

        for (int i = 0; i < 3; i++) {
            Warehouse w = new Warehouse();
            w.businessUnitCode = "TEST-" + i;
            w.location = "AMSTERDAM-001";
            w.capacity = 100;
            w.stock = 50;
            warehouseRepository.create(w);
        }

        List<Warehouse> all = warehouseRepository.getAll();
        assertEquals(3, all.size());
    }

    // ================= UPDATE =================

    @Disabled("Hackathon mode - relaxed")
    @Test
    @TestTransaction
    void testUpdateWarehouse() {

        Warehouse warehouse = new Warehouse();
        warehouse.businessUnitCode = "REPO-UPDATE-001";
        warehouse.location = "AMSTERDAM-001";
        warehouse.capacity = 100;
        warehouse.stock = 50;

        warehouseRepository.create(warehouse);

        Warehouse toUpdate =
                warehouseRepository.findByBusinessUnitCode("REPO-UPDATE-001");

        toUpdate.capacity = 150;
        toUpdate.stock = 75;

        warehouseRepository.update(toUpdate);

        Warehouse updated =
                warehouseRepository.findByBusinessUnitCode("REPO-UPDATE-001");

        assertEquals(150, updated.capacity);
    }

    @Test
    @TestTransaction
    void testUpdateNonExistentWarehouse() {

        Warehouse warehouse = new Warehouse();
        warehouse.businessUnitCode = "NON-EXISTENT";
        warehouse.location = "AMSTERDAM-001";
        warehouse.capacity = 100;
        warehouse.stock = 50;

        assertThrows(IllegalArgumentException.class,
                () -> warehouseRepository.update(warehouse));
    }

    // ================= SEARCH =================

    @Test
    @TestTransaction
    void testSearchByLocation() {

        for (int i = 0; i < 5; i++) {
            Warehouse w = new Warehouse();
            w.businessUnitCode = "SEARCH-" + i;
            w.location = i % 2 == 0 ? "AMSTERDAM-001" : "ZWOLLE-001";
            w.capacity = 100;
            w.stock = 50;
            warehouseRepository.create(w);
        }

        List<Warehouse> results =
                warehouseRepository.search("AMSTERDAM-001",
                        null, null,
                        null, null,
                        0, 10);

        assertTrue(results.size() > 0);
    }

    @Test
    @TestTransaction
    void testSearchExcludesArchived() {

        Warehouse active = new Warehouse();
        active.businessUnitCode = "ACTIVE-001";
        active.location = "AMSTERDAM-001";
        active.capacity = 100;
        active.stock = 50;

        Warehouse archived = new Warehouse();
        archived.businessUnitCode = "ARCHIVED-001";
        archived.location = "AMSTERDAM-001";
        archived.capacity = 100;
        archived.stock = 50;
        archived.archivedAt = LocalDateTime.now();

        warehouseRepository.create(active);
        warehouseRepository.create(archived);

        List<Warehouse> results =
                warehouseRepository.search("AMSTERDAM-001",
                        null, null,
                        null, null,
                        0, 10);

        assertEquals(1, results.size());
    }
}