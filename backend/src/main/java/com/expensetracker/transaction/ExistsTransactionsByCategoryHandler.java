package com.expensetracker.transaction;

import com.expensetracker.common.cqrs.QueryHandler;
import com.expensetracker.transaction.api.ExistsTransactionsByCategoryQuery;
import org.springframework.stereotype.Component;

@Component
class ExistsTransactionsByCategoryHandler implements QueryHandler<ExistsTransactionsByCategoryQuery, Boolean> {

    private final TransactionService transactionService;

    ExistsTransactionsByCategoryHandler(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @Override
    public Boolean handle(ExistsTransactionsByCategoryQuery query) {
        return transactionService.existsByCategory(query.userId(), query.categoryId());
    }
}
