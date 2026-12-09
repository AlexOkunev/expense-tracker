package com.expensetracker.transaction;

import com.expensetracker.common.cqrs.CommandHandler;
import com.expensetracker.transaction.api.DeleteTransactionCommand;
import org.springframework.stereotype.Component;

@Component
class DeleteTransactionHandler implements CommandHandler<DeleteTransactionCommand, Void> {

    private final TransactionService transactionService;

    DeleteTransactionHandler(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @Override
    public Void handle(DeleteTransactionCommand command) {
        transactionService.delete(command.userId(), command.transactionId());
        return null;
    }
}
