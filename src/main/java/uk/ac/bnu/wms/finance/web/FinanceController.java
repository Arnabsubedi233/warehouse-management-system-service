package uk.ac.bnu.wms.finance.web;

import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uk.ac.bnu.wms.finance.application.FinanceApplicationService;
import uk.ac.bnu.wms.finance.application.dto.FinanceSummaryResponse;
import uk.ac.bnu.wms.finance.application.dto.FinancialTransactionResponse;

@RestController
@RequestMapping("/api/finance")
public class FinanceController {

    private final FinanceApplicationService financeApplicationService;

    public FinanceController(FinanceApplicationService financeApplicationService) {
        this.financeApplicationService = financeApplicationService;
    }

    @GetMapping("/summary")
    public FinanceSummaryResponse getSummary(
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
        @RequestParam(required = false) String transactionType
    ) {
        return financeApplicationService.getSummary(from, to, transactionType);
    }

    @GetMapping("/transactions")
    public List<FinancialTransactionResponse> listTransactions(
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
        @RequestParam(required = false) String transactionType
    ) {
        return financeApplicationService.listTransactions(from, to, transactionType);
    }
}
