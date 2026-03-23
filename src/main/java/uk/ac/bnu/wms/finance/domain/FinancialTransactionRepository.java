package uk.ac.bnu.wms.finance.domain;

import java.util.List;

public interface FinancialTransactionRepository {

    List<FinancialTransaction> findAll();

    FinancialTransaction save(FinancialTransaction financialTransaction);
}
