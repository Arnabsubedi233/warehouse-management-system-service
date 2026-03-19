package uk.ac.bnu.wms.supplier.infrastructure;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;
import uk.ac.bnu.wms.supplier.domain.Supplier;
import uk.ac.bnu.wms.supplier.domain.SupplierRepository;

@Repository
public class InMemorySupplierRepository implements SupplierRepository {

    private final Map<UUID, Supplier> suppliers = new LinkedHashMap<>();

    public InMemorySupplierRepository() {
        save(new Supplier(
            UUID.fromString("8d7277f1-4452-4d96-bdc2-e7b0e77e87f1"),
            "North Valley Industrial Supply",
            "Tina Morris",
            "tina.morris@nvis.example",
            "+44 1494 100001",
            true
        ));
        save(new Supplier(
            UUID.fromString("b8b0bf0e-7e92-4c90-9f3d-35a86f3d2f34"),
            "Thames Safety Components",
            "Raj Patel",
            "raj.patel@tsc.example",
            "+44 1494 100002",
            true
        ));
        save(new Supplier(
            UUID.fromString("d8b7d400-30a0-4813-8f13-a3d337d8898d"),
            "Beacon Electrical Wholesale",
            "Emma Green",
            "emma.green@bew.example",
            "+44 1494 100003",
            false
        ));
    }

    @Override
    public List<Supplier> findAll() {
        return List.copyOf(suppliers.values());
    }

    @Override
    public Optional<Supplier> findById(UUID supplierId) {
        return Optional.ofNullable(suppliers.get(supplierId));
    }

    @Override
    public Supplier save(Supplier supplier) {
        suppliers.put(supplier.getId(), supplier);
        return supplier;
    }

    @Override
    public void deleteById(UUID supplierId) {
        suppliers.remove(supplierId);
    }
}
