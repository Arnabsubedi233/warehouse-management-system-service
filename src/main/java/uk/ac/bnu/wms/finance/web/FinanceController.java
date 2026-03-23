package uk.ac.bnu.wms.finance.web;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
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
    public FinanceSummaryResponse getSummary() {
        return financeApplicationService.getSummary();
    }

    @GetMapping("/transactions")
    public List<FinancialTransactionResponse> listTransactions() {
        return financeApplicationService.listTransactions();
    }
}
