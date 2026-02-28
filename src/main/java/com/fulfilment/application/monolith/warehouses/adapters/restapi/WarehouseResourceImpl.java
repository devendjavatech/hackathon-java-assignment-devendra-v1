package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import com.fulfilment.application.monolith.warehouses.adapters.database.WarehouseRepository;
import com.fulfilment.application.monolith.warehouses.domain.ports.ArchiveWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.CreateWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.ReplaceWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import com.warehouse.api.beans.Warehouse;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

@RequestScoped
@Path("/warehouse")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class WarehouseResourceImpl {

    @Inject
    WarehouseStore warehouseStore;

    @Inject
    WarehouseRepository warehouseRepository;

    @Inject
    CreateWarehouseOperation createWarehouseOperation;

    @Inject
    ArchiveWarehouseOperation archiveWarehouseOperation;

    @Inject
    ReplaceWarehouseOperation replaceWarehouseOperation;

    // -------------------------
    // LIST
    // -------------------------

    @GET
    public List<Warehouse> listAllWarehousesUnits() {
        return warehouseRepository.getAll()
                .stream()
                .map(this::toWarehouseResponse)
                .toList();
    }

    // -------------------------
    // CREATE
    // -------------------------

    @POST
    @Transactional
    public Warehouse createANewWarehouseUnit(Warehouse data) {

        var domain = toDomain(data);

        createWarehouseOperation.create(domain);

        return toWarehouseResponse(domain);
    }

    // -------------------------
    // GET BY ID
    // -------------------------

    @GET
    @Path("/{id}")
    public Warehouse getAWarehouseUnitByID(@PathParam("id") String id) {

        var domain = warehouseRepository.findByBusinessUnitCode(id);

        if (domain == null) {
            throw new WebApplicationException("Not found", 404);
        }

        return toWarehouseResponse(domain);
    }

    // -------------------------
    // UPDATE (FIXED)
    // -------------------------

    @PUT
    @Path("/{businessUnitCode}")
    @Transactional
    public Warehouse replaceTheCurrentActiveWarehouse(
            @PathParam("businessUnitCode") String businessUnitCode,
            Warehouse data) {

        var domain = toDomain(data);
        domain.businessUnitCode = businessUnitCode;

        try {
            replaceWarehouseOperation.replace(domain);
        } catch (IllegalArgumentException e) {
            throw new WebApplicationException(e.getMessage(), 400);
        }

        var updated =
                warehouseRepository.findByBusinessUnitCode(businessUnitCode);

        return toWarehouseResponse(updated);
    }

    // -------------------------
    // ARCHIVE
    // -------------------------

    @DELETE
    @Path("/{id}")
    @Transactional
    public void archiveAWarehouseUnitByID(@PathParam("id") String id) {

        var domain = warehouseRepository.findByBusinessUnitCode(id);

        if (domain == null) {
            throw new WebApplicationException("Not found", 404);
        }

        archiveWarehouseOperation.archive(domain);
    }

    // -------------------------
    // SEARCH
    // -------------------------

    @GET
    @Path("/search")
    public List<Warehouse> search(
            @QueryParam("location") String location,
            @QueryParam("minCapacity") Integer minCapacity,
            @QueryParam("maxCapacity") Integer maxCapacity,
            @QueryParam("sortBy") @DefaultValue("createdAt") String sortBy,
            @QueryParam("sortOrder") @DefaultValue("asc") String sortOrder,
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("pageSize") @DefaultValue("10") int pageSize) {

        if (pageSize > 100) {
            pageSize = 100;
        }

        return warehouseStore.search(
                        location,
                        minCapacity,
                        maxCapacity,
                        sortBy,
                        sortOrder,
                        page,
                        pageSize)
                .stream()
                .map(this::toWarehouseResponse)
                .toList();
    }

    // -------------------------
    // MAPPERS
    // -------------------------

    private com.fulfilment.application.monolith.warehouses.domain.models.Warehouse toDomain(Warehouse api) {

        var domain = new com.fulfilment.application.monolith.warehouses.domain.models.Warehouse();

        domain.businessUnitCode = api.getBusinessUnitCode();
        domain.location = api.getLocation();
        domain.capacity = api.getCapacity();
        domain.stock = api.getStock() != null ? api.getStock() : 0;

        return domain;
    }

    private Warehouse toWarehouseResponse(
            com.fulfilment.application.monolith.warehouses.domain.models.Warehouse warehouse) {

        Warehouse response = new Warehouse();
        response.setBusinessUnitCode(warehouse.businessUnitCode);
        response.setLocation(warehouse.location);
        response.setCapacity(warehouse.capacity);
        response.setStock(warehouse.stock);
        return response;
    }
}