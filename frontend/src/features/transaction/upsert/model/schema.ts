import { z } from "zod";

// ограничения совпадают с TransactionRequest на бекенде; сумма в форме — строка, чтобы принять «1499,90»
export const transactionSchema = z.object({
  type: z.enum(["EXPENSE", "INCOME"], "Выберите тип"),
  amount: z
    .string()
    .trim()
    .min(1, "Введите сумму")
    .regex(/^\d{1,12}([.,]\d{1,2})?$/, "Не больше 12 цифр до запятой и 2 после")
    .refine((value) => toAmount(value) > 0, "Сумма должна быть больше нуля"),
  categoryId: z.string().min(1, "Выберите категорию"),
  date: z.string().regex(/^\d{4}-\d{2}-\d{2}$/, "Укажите дату"),
  description: z.string().trim().max(200, "Не больше 200 символов"),
});

export type TransactionValues = z.infer<typeof transactionSchema>;

/** Сумма из поля формы в число для API («1 499,9» → 1499.9). */
export function toAmount(value: string): number {
  return Number(value.trim().replace(",", "."));
}
