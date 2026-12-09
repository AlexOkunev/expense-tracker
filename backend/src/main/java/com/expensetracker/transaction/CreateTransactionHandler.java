package com.expensetracker.transaction;

import com.expensetracker.common.cqrs.CommandHandler;
import com.expensetracker.transaction.api.CreateTransactionCommand;
import com.expensetracker.transaction.api.TransactionView;
import org.springframework.stereotype.Component;

@Component
class CreateTransactionHandler implements CommandHandler<CreateTransactionCommand, TransactionView> {

    private final TransactionService transactionService;

    CreateTransactionHandler(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @Override
    public TransactionView handle(CreateTransactionCommand command) {
        return transactionService.create(command.userId(), command.type(), command.amount(), command.categoryId(),
                command.date(), command.description()).toView();
    }
}
