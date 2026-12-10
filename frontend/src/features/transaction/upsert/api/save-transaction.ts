"use server";

import { revalidatePath } from "next/cache";
import { redirect } from "next/navigation";
import { z } from "zod";
import { getSessionToken } from "@/entities/session";
import { api, bearer, problemToFormResult } from "@/shared/api";
import { routes } from "@/shared/config";
import { firstFieldErrors, type FormActionResult } from "@/shared/lib/form";
import { toAmount, type TransactionValues, transactionSchema } from "../model/schema";

/**
 * Создаёт транзакцию (без `id`) или полностью заменяет существующую.
 * Успех — пустой результат и обновлённый список; иначе ошибки для формы.
 */
export async function saveTransaction(
  values: TransactionValues,
  id?: string,
): Promise<FormActionResult<TransactionValues>> {
  const parsed = transactionSchema.safeParse(values);
  if (!parsed.success) {
    return firstFieldErrors(z.flattenError(parsed.error).fieldErrors);
  }
  const token = await getSessionToken();
  if (!token) redirect(routes.login);

  const body = {
    type: parsed.data.type,
    amount: toAmount(parsed.data.amount),
    categoryId: parsed.data.categoryId,
    date: parsed.data.date,
    description: parsed.data.description || undefined,
  };

  let result;
  try {
    result = id
      ? await api.PUT("/api/transactions/{id}", { params: { path: { id } }, body, headers: bearer(token) })
      : await api.POST("/api/transactions", { body, headers: bearer(token) });
  } catch {
    return { formError: "Сервер недоступен. Попробуйте позже." };
  }
  if (result.response.status === 401) redirect(routes.login);
  if (!result.data) {
    return problemToFormResult(result.error);
  }

  // транзакцию создают из меню на любом экране, а суммы видны на главной и в категориях
  revalidatePath(routes.home, "layout");
  return {};
}
