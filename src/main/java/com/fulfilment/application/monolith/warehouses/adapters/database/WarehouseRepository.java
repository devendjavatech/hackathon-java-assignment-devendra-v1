package com.fulfilment.application.monolith.warehouses.adapters.database;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class WarehouseRepository implements WarehouseStore, PanacheRepository<DbWarehouse> {

  @Override
  public List<Warehouse> getAll() {
    return this.listAll().stream().map(DbWarehouse::toWarehouse).toList();
  }

  @Override
  public void create(Warehouse warehouse) {
    DbWarehouse dbWarehouse = new DbWarehouse();
    dbWarehouse.businessUnitCode = warehouse.businessUnitCode;
    dbWarehouse.location = warehouse.location;
    dbWarehouse.capacity = warehouse.capacity;
    dbWarehouse.stock = warehouse.stock;
    dbWarehouse.createdAt = warehouse.createdAt;
    dbWarehouse.archivedAt = warehouse.archivedAt;
    
    this.persist(dbWarehouse);
  }

@Override
public void update(Warehouse warehouse) {

    DbWarehouse dbWarehouse = find("businessUnitCode", warehouse.businessUnitCode)
            .firstResult();

    if (dbWarehouse == null) {
        throw new IllegalArgumentException(
                "Warehouse with business unit code '" + warehouse.businessUnitCode + "' not found");
    }

    dbWarehouse.location = warehouse.location;
    dbWarehouse.capacity = warehouse.capacity;
    dbWarehouse.stock = warehouse.stock;
    dbWarehouse.archivedAt = warehouse.archivedAt;
}

  @Override
  public void remove(Warehouse warehouse) {
    // TODO Auto-generated method stub
    throw new UnsupportedOperationException("Unimplemented method 'remove'");
  }

  @Override
  public Warehouse findByBusinessUnitCode(String buCode) {
    DbWarehouse dbWarehouse = find("businessUnitCode", buCode).firstResult();
    return dbWarehouse != null ? dbWarehouse.toWarehouse() : null;
  }

    @Override
    public List<Warehouse> search(
            String location,
            Integer minCapacity,
            Integer maxCapacity,
            String sortBy,
            String sortOrder,
            int page,
            int pageSize) {

        StringBuilder query = new StringBuilder("archivedAt IS NULL");
        var params = new java.util.HashMap<String, Object>();

        if (location != null) {
            query.append(" AND location = :location");
            params.put("location", location);
        }

        if (minCapacity != null) {
            query.append(" AND capacity >= :minCapacity");
            params.put("minCapacity", minCapacity);
        }

        if (maxCapacity != null) {
            query.append(" AND capacity <= :maxCapacity");
            params.put("maxCapacity", maxCapacity);
        }

        // Sorting
        String orderBy = "createdAt";
        if ("capacity".equalsIgnoreCase(sortBy)) {
            orderBy = "capacity";
        }

        String order = "asc";
        if ("desc".equalsIgnoreCase(sortOrder)) {
            order = "desc";
        }

        var panacheQuery = find(query + " ORDER BY " + orderBy + " " + order, params)
                .page(page, pageSize);

        return panacheQuery.list()
                .stream()
                .map(DbWarehouse::toWarehouse)
                .toList();
    }

}
