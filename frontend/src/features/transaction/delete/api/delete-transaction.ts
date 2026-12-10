"use server";

import { revalidatePath } from "next/cache";
import { redirect } from "next/navigation";
import { getSessionToken } from "@/entities/session";
import { api, bearer, isProblemDetail } from "@/shared/api";
import { routes } from "@/shared/config";

/** Удаляет транзакцию; возвращает текст ошибки или `undefined` при успехе. Уже удалённая — тоже успех. */
export async function deleteTransaction(id: string): Promise<string | undefined> {
  const token = await getSessionToken();
  if (!token) redirect(routes.login);

  let result;
  try {
    result = await api.DELETE("/api/transactions/{id}", { params: { path: { id } }, headers: bearer(token) });
  } catch {
    return "Сервер недоступен. Попробуйте позже.";
  }
  const { status } = result.response;
  if (status === 401) redirect(routes.login);
  if (status !== 204 && status !== 404) {
    // ProblemDetail не описан в OpenAPI-схеме, поэтому тип error — never
    const error: unknown = result.error;
    return (isProblemDetail(error) && error.detail) || "Не удалось удалить транзакцию. Попробуйте ещё раз.";
  }

  // транзакцию создают из меню на любом экране, а суммы видны на главной и в категориях
  revalidatePath(routes.home, "layout");
  return undefined;
}
