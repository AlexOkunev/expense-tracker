"use client";

import { zodResolver } from "@hookform/resolvers/zod";
import { AlertCircle } from "lucide-react";
import { type ReactNode, useState, useTransition } from "react";
import { Controller, useForm } from "react-hook-form";
import type { Category } from "@/entities/category";
import { type Transaction, type TransactionType, transactionTypeLabels } from "@/entities/transaction";
import { applyFormResult } from "@/shared/lib/form";
import { Alert, AlertDescription } from "@/shared/ui/alert";
import { Button } from "@/shared/ui/button";
import {
  Dialog,
  DialogClose,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
  DialogTrigger,
} from "@/shared/ui/dialog";
import { Field, FieldError, FieldGroup, FieldLabel } from "@/shared/ui/field";
import { InputField } from "@/shared/ui/input-field";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/shared/ui/select";
import { saveTransaction } from "../api/save-transaction";
import { type TransactionValues, transactionSchema } from "../model/schema";

type TransactionDialogProps = {
  categories: Category[];
  /** Редактируемая транзакция; без неё диалог создаёт новую. */
  transaction?: Transaction;
  trigger: ReactNode;
};

/** Сегодняшняя дата в часовом поясе пользователя, `YYYY-MM-DD`. */
function today(): string {
  const now = new Date();
  return new Date(now.getTime() - now.getTimezoneOffset() * 60_000).toISOString().slice(0, 10);
}

function initialValues(transaction?: Transaction): TransactionValues {
  return transaction
    ? {
        type: transaction.type,
        amount: transaction.amount.toFixed(2),
        categoryId: transaction.categoryId,
        date: transaction.date,
        description: transaction.description ?? "",
      }
    : { type: "EXPENSE", amount: "", categoryId: "", date: today(), description: "" };
}

/** Диалог с формой создания или редактирования транзакции. */
export function TransactionDialog({ categories, transaction, trigger }: TransactionDialogProps) {
  const [open, setOpen] = useState(false);
  const [isPending, startTransition] = useTransition();
  const [formError, setFormError] = useState<string>();
  const form = useForm<TransactionValues>({
    resolver: zodResolver(transactionSchema),
    defaultValues: initialValues(transaction),
  });

  const onOpenChange = (next: boolean) => {
    if (next) {
      // каждый раз начинаем с актуальных значений (и сегодняшней даты на клиенте)
      form.reset(initialValues(transaction));
      setFormError(undefined);
    }
    setOpen(next);
  };

  const onSubmit = form.handleSubmit((values) => {
    setFormError(undefined);
    startTransition(async () => {
      const result = await saveTransaction(values, transaction?.id);
      const error = applyFormResult(form, result);
      if (result.fieldErrors || error) {
        setFormError(error);
      } else {
        setOpen(false);
      }
    });
  });

  const title = transaction ? "Изменить транзакцию" : "Новая транзакция";

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogTrigger asChild>{trigger}</DialogTrigger>
      <DialogContent>
        <DialogHeader>
          <DialogTitle>{title}</DialogTitle>
          <DialogDescription>Сумма всегда положительная — доход это или расход, задаёт тип.</DialogDescription>
        </DialogHeader>
        <form onSubmit={onSubmit} noValidate>
          <FieldGroup>
            {formError && (
              <Alert variant="destructive">
                <AlertCircle />
                <AlertDescription>{formError}</AlertDescription>
              </Alert>
            )}
            <div className="grid gap-4 sm:grid-cols-2">
              <Controller
                control={form.control}
                name="type"
                render={({ field, fieldState }) => (
                  <Field data-invalid={fieldState.invalid}>
                    <FieldLabel htmlFor="transaction-type">Тип</FieldLabel>
                    <Select value={field.value} onValueChange={(value) => field.onChange(value as TransactionType)}>
                      <SelectTrigger id="transaction-type" className="h-10 w-full" aria-invalid={fieldState.invalid}>
                        <SelectValue />
                      </SelectTrigger>
                      <SelectContent>
                        {(Object.keys(transactionTypeLabels) as TransactionType[]).map((type) => (
                          <SelectItem key={type} value={type}>
                            {transactionTypeLabels[type]}
                          </SelectItem>
                        ))}
                      </SelectContent>
                    </Select>
                    {fieldState.invalid && <FieldError errors={[fieldState.error]} />}
                  </Field>
                )}
              />
              <InputField
                control={form.control}
                name="amount"
                label="Сумма"
                inputMode="decimal"
                placeholder="0,00"
                autoComplete="off"
              />
            </div>
            <div className="grid gap-4 sm:grid-cols-2">
              <Controller
                control={form.control}
                name="categoryId"
                render={({ field, fieldState }) => (
                  <Field data-invalid={fieldState.invalid}>
                    <FieldLabel htmlFor="transaction-category">Категория</FieldLabel>
                    <Select value={field.value} onValueChange={field.onChange}>
                      <SelectTrigger id="transaction-category" className="h-10 w-full" aria-invalid={fieldState.invalid}>
                        <SelectValue placeholder="Выберите категорию" />
                      </SelectTrigger>
                      <SelectContent>
                        {categories.map((category) => (
                          <SelectItem key={category.id} value={category.id}>
                            <span aria-hidden className="size-2.5 rounded-full" style={{ backgroundColor: category.color }} />
                            {category.name}
                          </SelectItem>
                        ))}
                      </SelectContent>
                    </Select>
                    {fieldState.invalid && <FieldError errors={[fieldState.error]} />}
                  </Field>
                )}
              />
              <InputField control={form.control} name="date" label="Дата" type="date" />
            </div>
            <InputField
              control={form.control}
              name="description"
              label="Описание"
              placeholder="Необязательно"
              autoComplete="off"
            />
            <DialogFooter>
              <DialogClose asChild>
                <Button type="button" variant="outline">
                  Отмена
                </Button>
              </DialogClose>
              <Button type="submit" className="font-bold" disabled={isPending}>
                {isPending ? "Сохраняем…" : "Сохранить"}
              </Button>
            </DialogFooter>
          </FieldGroup>
        </form>
      </DialogContent>
    </Dialog>
  );
}
