package com.expensetracker.transaction;

import com.expensetracker.common.cqrs.QueryHandler;
import com.expensetracker.transaction.api.FindTransactionsQuery;
import com.expensetracker.transaction.api.TransactionPage;
import org.springframework.stereotype.Component;

@Component
class FindTransactionsHandler implements QueryHandler<FindTransactionsQuery, TransactionPage> {

    private final TransactionService transactionService;

    FindTransactionsHandler(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @Override
    public TransactionPage handle(FindTransactionsQuery query) {
        return transactionService.find(query);
    }
}
