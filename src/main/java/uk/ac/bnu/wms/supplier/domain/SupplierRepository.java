package uk.ac.bnu.wms.supplier.domain;

import java.util.List;

public interface SupplierRepository {

    List<Supplier> findAll();
}

