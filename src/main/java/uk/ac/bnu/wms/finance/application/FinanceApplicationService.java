package uk.ac.bnu.wms.finance.application;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import uk.ac.bnu.wms.finance.application.dto.FinanceSummaryResponse;
import uk.ac.bnu.wms.finance.application.dto.FinancialTransactionResponse;
import uk.ac.bnu.wms.finance.domain.FinancialTransaction;
import uk.ac.bnu.wms.finance.domain.FinancialTransactionRepository;
import uk.ac.bnu.wms.shared.application.BusinessRuleViolationException;

@Service
public class FinanceApplicationService {

    private final FinancialTransactionRepository financialTransactionRepository;

    public FinanceApplicationService(FinancialTransactionRepository financialTransactionRepository) {
        this.financialTransactionRepository = financialTransactionRepository;
    }

    public List<FinancialTransactionResponse> listTransactions(LocalDate from, LocalDate to, String transactionType) {
        return filterTransactions(from, to, transactionType).stream()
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

    public FinanceSummaryResponse getSummary(LocalDate from, LocalDate to, String transactionType) {
        List<FinancialTransaction> transactions = filterTransactions(from, to, transactionType);

        BigDecimal salesTotal = transactions.stream()
            .filter(transaction -> "SALE".equals(transaction.transactionType()))
            .map(FinancialTransaction::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal purchaseTotal = transactions.stream()
            .filter(transaction -> "PURCHASE".equals(transaction.transactionType()))
            .map(FinancialTransaction::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal netCashPosition = transactions.stream()
            .map(FinancialTransaction::signedAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new FinanceSummaryResponse(
            salesTotal,
            purchaseTotal,
            netCashPosition,
            transactions.size()
        );
    }

    private List<FinancialTransaction> filterTransactions(LocalDate from, LocalDate to, String transactionType) {
        validateDateRange(from, to);
        String normalizedTransactionType = normalizeTransactionType(transactionType);

        return financialTransactionRepository.findAll().stream()
            .filter(transaction -> from == null || !transaction.getOccurredOn().isBefore(from))
            .filter(transaction -> to == null || !transaction.getOccurredOn().isAfter(to))
            .filter(transaction -> normalizedTransactionType == null
                || normalizedTransactionType.equals(transaction.transactionType()))
            .toList();
    }

    private void validateDateRange(LocalDate from, LocalDate to) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new BusinessRuleViolationException("from must be on or before to");
        }
    }

    private String normalizeTransactionType(String transactionType) {
        if (transactionType == null || transactionType.isBlank() || "ALL".equalsIgnoreCase(transactionType)) {
            return null;
        }

        String normalizedTransactionType = transactionType.trim().toUpperCase();
        if (!"SALE".equals(normalizedTransactionType) && !"PURCHASE".equals(normalizedTransactionType)) {
            throw new BusinessRuleViolationException("transactionType must be SALE or PURCHASE");
        }
        return normalizedTransactionType;
    }
}
