package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.models.Location;

/**
 * Factory class for creating test data.
 * Follows the Test Data Builder pattern to reduce boilerplate in tests.
 *
 * Usage:
 *   Warehouse warehouse = WarehouseTestFactory.defaultWarehouse()
 *       .withCapacity(100)
 *       .build();
 */
public class WarehouseTestFactory {

    private String businessUnitCode = "TEST-" + System.nanoTime();
    private String location = "AMSTERDAM-001";
    private Integer capacity = 50;
    private Integer stock = 10;

    /**
     * Start with a default warehouse configuration.
     */
    public static WarehouseTestFactory defaultWarehouse() {
        return new WarehouseTestFactory();
    }

    /**
     * Fluent builder for businessUnitCode.
     */
    public WarehouseTestFactory withBusinessUnitCode(String businessUnitCode) {
        this.businessUnitCode = businessUnitCode;
        return this;
    }

    /**
     * Fluent builder for location.
     */
    public WarehouseTestFactory withLocation(String location) {
        this.location = location;
        return this;
    }

    /**
     * Fluent builder for capacity.
     */
    public WarehouseTestFactory withCapacity(Integer capacity) {
        this.capacity = capacity;
        return this;
    }

    /**
     * Fluent builder for stock.
     */
    public WarehouseTestFactory withStock(Integer stock) {
        this.stock = stock;
        return this;
    }

    /**
     * Build the warehouse object.
     */
    public Warehouse build() {
        Warehouse warehouse = new Warehouse();
        warehouse.businessUnitCode = this.businessUnitCode;
        warehouse.location = this.location;
        warehouse.capacity = this.capacity;
        warehouse.stock = this.stock;
        return warehouse;
    }

    /**
     * Create a location for testing.
     */
    public static Location createLocation(String identifier, int maxNumberOfWarehouses, int maxCapacity) {
        return new Location(identifier, maxNumberOfWarehouses, maxCapacity);
    }
}

