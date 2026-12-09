package com.expensetracker.transaction;

import com.expensetracker.common.cqrs.QueryHandler;
import com.expensetracker.transaction.api.GetTransactionQuery;
import com.expensetracker.transaction.api.TransactionView;
import org.springframework.stereotype.Component;

@Component
class GetTransactionHandler implements QueryHandler<GetTransactionQuery, TransactionView> {

    private final TransactionService transactionService;

    GetTransactionHandler(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @Override
    public TransactionView handle(GetTransactionQuery query) {
        return transactionService.getOwned(query.userId(), query.transactionId()).toView();
    }
}
