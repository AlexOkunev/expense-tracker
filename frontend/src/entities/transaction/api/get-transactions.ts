import "server-only";

import { api, bearer } from "@/shared/api";
import type { TransactionFilters, TransactionPage } from "../model/types";

export const TRANSACTIONS_PAGE_SIZE = 10;

/** Страница транзакций пользователя; `null`, если токен недействителен (401). */
export async function getTransactions(token: string, filters: TransactionFilters): Promise<TransactionPage | null> {
  const { data, response } = await api.GET("/api/transactions", {
    headers: bearer(token),
    params: { query: { ...filters, size: TRANSACTIONS_PAGE_SIZE } },
    cache: "no-store",
  });
  if (response.status === 401) return null;
  if (!data) throw new Error(`GET /api/transactions: ${response.status}`);
  return data as TransactionPage;
}
