"use server";

import { revalidatePath } from "next/cache";
import { redirect } from "next/navigation";
import { z } from "zod";
import { getSessionToken } from "@/entities/session";
import { api, bearer, isProblemDetail, problemToFormResult } from "@/shared/api";
import { routes } from "@/shared/config";
import { firstFieldErrors, type FormActionResult } from "@/shared/lib/form";
import { type CategoryValues, categorySchema } from "../model/schema";

/**
 * Создаёт категорию (без `id`) или полностью заменяет существующую.
 * Успех — пустой результат и обновлённые экраны; иначе ошибки для формы.
 */
export async function saveCategory(values: CategoryValues, id?: string): Promise<FormActionResult<CategoryValues>> {
  const parsed = categorySchema.safeParse(values);
  if (!parsed.success) {
    return firstFieldErrors(z.flattenError(parsed.error).fieldErrors);
  }
  const token = await getSessionToken();
  if (!token) redirect(routes.login);

  const body = parsed.data;
  let result;
  try {
    result = id
      ? await api.PUT("/api/categories/{id}", { params: { path: { id } }, body, headers: bearer(token) })
      : await api.POST("/api/categories", { body, headers: bearer(token) });
  } catch {
    return { formError: "Сервер недоступен. Попробуйте позже." };
  }
  if (result.response.status === 401) redirect(routes.login);
  if (!result.data) {
    const error: unknown = result.error;
    // 409 — категория с таким названием уже есть: показываем у поля названия
    if (result.response.status === 409 && isProblemDetail(error) && error.detail) {
      return { fieldErrors: { name: error.detail } };
    }
    return problemToFormResult(error);
  }

  // категории видны на всех экранах приложения
  revalidatePath(routes.home, "layout");
  return {};
}
