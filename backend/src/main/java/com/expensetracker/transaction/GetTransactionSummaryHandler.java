package com.expensetracker.transaction;

import com.expensetracker.common.cqrs.QueryHandler;
import com.expensetracker.transaction.api.GetTransactionSummaryQuery;
import com.expensetracker.transaction.api.TransactionSummary;
import org.springframework.stereotype.Component;

@Component
class GetTransactionSummaryHandler implements QueryHandler<GetTransactionSummaryQuery, TransactionSummary> {

    private final TransactionService transactionService;

    GetTransactionSummaryHandler(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @Override
    public TransactionSummary handle(GetTransactionSummaryQuery query) {
        return transactionService.summary(query);
    }
}
