package uk.ac.bnu.wms.dashboard.application;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import uk.ac.bnu.wms.dashboard.application.dto.DashboardSummaryResponse;
import uk.ac.bnu.wms.finance.domain.FinancialTransactionRepository;
import uk.ac.bnu.wms.inventory.domain.StockItemRepository;
import uk.ac.bnu.wms.inventory.domain.StockStatus;
import uk.ac.bnu.wms.orders.domain.CustomerOrderRepository;
import uk.ac.bnu.wms.orders.domain.OrderStatus;
import uk.ac.bnu.wms.supplier.domain.SupplierRepository;

@Service
public class DashboardSummaryService {

    private final SupplierRepository supplierRepository;
    private final StockItemRepository stockItemRepository;
    private final CustomerOrderRepository customerOrderRepository;
    private final FinancialTransactionRepository financialTransactionRepository;

    public DashboardSummaryService(
        SupplierRepository supplierRepository,
        StockItemRepository stockItemRepository,
        CustomerOrderRepository customerOrderRepository,
        FinancialTransactionRepository financialTransactionRepository
    ) {
        this.supplierRepository = supplierRepository;
        this.stockItemRepository = stockItemRepository;
        this.customerOrderRepository = customerOrderRepository;
        this.financialTransactionRepository = financialTransactionRepository;
    }

    public DashboardSummaryResponse summarise() {
        List<DashboardSummaryResponse.LowStockAlert> lowStockAlerts = stockItemRepository.findAll().stream()
            .map(item -> new DashboardSummaryResponse.LowStockAlert(
                item.getSku(),
                item.getName(),
                item.getQuantityOnHand(),
                item.getReorderThreshold(),
                item.calculateStatus()
            ))
            .filter(alert -> alert.status() != StockStatus.NORMAL)
            .toList();

        int activeSuppliers = (int) supplierRepository.findAll().stream()
            .filter(supplier -> supplier.isActive())
            .count();

        int openOrders = (int) customerOrderRepository.findAll().stream()
            .filter(order -> order.getStatus() != OrderStatus.FULFILLED)
            .count();

        BigDecimal openOrderValue = customerOrderRepository.findAll().stream()
            .filter(order -> order.getStatus() != OrderStatus.FULFILLED)
            .map(order -> order.totalValue())
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal netCashPosition = financialTransactionRepository.findAll().stream()
            .map(transaction -> transaction.signedAmount())
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new DashboardSummaryResponse(
            activeSuppliers,
            stockItemRepository.findAll().size(),
            lowStockAlerts.size(),
            openOrders,
            openOrderValue,
            netCashPosition,
            lowStockAlerts
        );
    }
}

