package uk.ac.bnu.wms.finance.infrastructure;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Repository;
import uk.ac.bnu.wms.finance.domain.FinancialTransaction;
import uk.ac.bnu.wms.finance.domain.FinancialTransactionRepository;
import uk.ac.bnu.wms.finance.domain.PurchaseTransaction;
import uk.ac.bnu.wms.finance.domain.SaleTransaction;

@Repository
public class InMemoryFinancialTransactionRepository implements FinancialTransactionRepository {

    private final Map<UUID, FinancialTransaction> transactions = new LinkedHashMap<>();

    public InMemoryFinancialTransactionRepository() {
        save(new PurchaseTransaction(
            UUID.fromString("fba1236a-cab7-4690-a62c-7cdd9f74767d"),
            "Purchase of steel bolts",
            LocalDate.of(2026, 3, 4),
            new BigDecimal("480.00")
        ));
        save(new PurchaseTransaction(
            UUID.fromString("80347795-1be2-457a-9ff4-f539d2c22842"),
            "Purchase of safety gloves",
            LocalDate.of(2026, 3, 10),
            new BigDecimal("120.00")
        ));
        save(new SaleTransaction(
            UUID.fromString("90ea2d41-a3ce-4df2-9f8a-962a749f87f7"),
            "Sale to Crown Build UK",
            LocalDate.of(2026, 3, 12),
            new BigDecimal("830.00")
        ));
        save(new SaleTransaction(
            UUID.fromString("f8c1520e-14ec-4d40-9b74-4a18978d78b0"),
            "Sale to Metro Facilities",
            LocalDate.of(2026, 3, 14),
            new BigDecimal("295.00")
        ));
    }

    @Override
    public List<FinancialTransaction> findAll() {
        return List.copyOf(transactions.values());
    }

    @Override
    public FinancialTransaction save(FinancialTransaction financialTransaction) {
        transactions.put(financialTransaction.getId(), financialTransaction);
        return financialTransaction;
    }
}
