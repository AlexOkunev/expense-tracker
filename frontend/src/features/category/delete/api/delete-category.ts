"use server";

import { revalidatePath } from "next/cache";
import { redirect } from "next/navigation";
import { getSessionToken } from "@/entities/session";
import { api, bearer, isProblemDetail } from "@/shared/api";
import { routes } from "@/shared/config";

/**
 * Удаляет категорию; возвращает текст ошибки или `undefined` при успехе. Уже удалённая — тоже успех.
 * Категорию с транзакциями бекенд не удаляет (409) — его сообщение показываем как есть.
 */
export async function deleteCategory(id: string): Promise<string | undefined> {
  const token = await getSessionToken();
  if (!token) redirect(routes.login);

  let result;
  try {
    result = await api.DELETE("/api/categories/{id}", { params: { path: { id } }, headers: bearer(token) });
  } catch {
    return "Сервер недоступен. Попробуйте позже.";
  }
  const { status } = result.response;
  if (status === 401) redirect(routes.login);
  if (status !== 204 && status !== 404) {
    // ProblemDetail не описан в OpenAPI-схеме, поэтому тип error — never
    const error: unknown = result.error;
    return (isProblemDetail(error) && error.detail) || "Не удалось удалить категорию. Попробуйте ещё раз.";
  }

  revalidatePath(routes.home, "layout");
  return undefined;
}
