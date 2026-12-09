package com.expensetracker.transaction;

import com.expensetracker.common.cqrs.CommandHandler;
import com.expensetracker.transaction.api.TransactionView;
import com.expensetracker.transaction.api.UpdateTransactionCommand;
import org.springframework.stereotype.Component;

@Component
class UpdateTransactionHandler implements CommandHandler<UpdateTransactionCommand, TransactionView> {

    private final TransactionService transactionService;

    UpdateTransactionHandler(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @Override
    public TransactionView handle(UpdateTransactionCommand command) {
        return transactionService.update(command.userId(), command.transactionId(), command.type(), command.amount(),
                command.categoryId(), command.date(), command.description()).toView();
    }
}
