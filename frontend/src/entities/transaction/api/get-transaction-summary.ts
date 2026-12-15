import "server-only";

import { api, bearer } from "@/shared/api";
import type { TransactionSummary } from "../model/types";

/** Итоги за период (`from`/`to` включительно); `null`, если токен недействителен (401). */
export async function getTransactionSummary(
  token: string,
  period: { from: string; to: string },
): Promise<TransactionSummary | null> {
  const { data, response } = await api.GET("/api/transactions/summary", {
    headers: bearer(token),
    params: { query: period },
    cache: "no-store",
  });
  if (response.status === 401) return null;
  if (!data) throw new Error(`GET /api/transactions/summary: ${response.status}`);
  return data as TransactionSummary;
}
