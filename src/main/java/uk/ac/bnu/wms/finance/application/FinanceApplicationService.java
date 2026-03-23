package uk.ac.bnu.wms.finance.application;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import uk.ac.bnu.wms.finance.application.dto.FinanceSummaryResponse;
import uk.ac.bnu.wms.finance.application.dto.FinancialTransactionResponse;
import uk.ac.bnu.wms.finance.domain.FinancialTransaction;
import uk.ac.bnu.wms.finance.domain.FinancialTransactionRepository;

@Service
public class FinanceApplicationService {

    private final FinancialTransactionRepository financialTransactionRepository;

    public FinanceApplicationService(FinancialTransactionRepository financialTransactionRepository) {
        this.financialTransactionRepository = financialTransactionRepository;
    }

    public List<FinancialTransactionResponse> listTransactions() {
        return financialTransactionRepository.findAll().stream()
            .sorted(Comparator.comparing(FinancialTransaction::getOccurredOn).reversed())
            .map(transaction -> new FinancialTransactionResponse(
                transaction.getId(),
                transaction.getDescription(),
                transaction.getOccurredOn(),
                transaction.getAmount(),
                transaction.signedAmount(),
                transaction.transactionType()
            ))
            .toList();
    }

    public FinanceSummaryResponse getSummary() {
        BigDecimal salesTotal = financialTransactionRepository.findAll().stream()
            .filter(transaction -> "SALE".equals(transaction.transactionType()))
            .map(FinancialTransaction::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal purchaseTotal = financialTransactionRepository.findAll().stream()
            .filter(transaction -> "PURCHASE".equals(transaction.transactionType()))
            .map(FinancialTransaction::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal netCashPosition = financialTransactionRepository.findAll().stream()
            .map(FinancialTransaction::signedAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new FinanceSummaryResponse(
            salesTotal,
            purchaseTotal,
            netCashPosition,
            financialTransactionRepository.findAll().size()
        );
    }
}
