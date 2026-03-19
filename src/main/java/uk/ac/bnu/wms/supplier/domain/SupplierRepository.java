package uk.ac.bnu.wms.supplier.domain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SupplierRepository {

    List<Supplier> findAll();

    Optional<Supplier> findById(UUID supplierId);

    Supplier save(Supplier supplier);

    void deleteById(UUID supplierId);
}
