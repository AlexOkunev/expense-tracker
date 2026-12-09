"use server";

import { redirect } from "next/navigation";
import { z } from "zod";
import { setSession } from "@/entities/session";
import { api, isProblemDetail, problemToFormResult } from "@/shared/api";
import { firstFieldErrors, type FormActionResult } from "@/shared/lib/form";
import { safeRedirectPath } from "@/shared/lib/url";
import { type RegisterValues, registerSchema } from "../model/schema";

/** Регистрация: бекенд сразу выдаёт токен — кладём его в cookie и делаем redirect. */
export async function register(
  values: RegisterValues,
  redirectTo?: string,
): Promise<FormActionResult<RegisterValues>> {
  const parsed = registerSchema.safeParse(values);
  if (!parsed.success) {
    return firstFieldErrors(z.flattenError(parsed.error).fieldErrors);
  }
  const { name, email, password } = parsed.data;

  let result;
  try {
    result = await api.POST("/api/auth/register", { body: { name, email, password } });
  } catch {
    return { formError: "Сервер недоступен. Попробуйте позже." };
  }
  if (!result.data) {
    if (result.response.status === 409 && isProblemDetail(result.error)) {
      return { fieldErrors: { email: "Этот email уже зарегистрирован" } };
    }
    return problemToFormResult(result.error);
  }

  await setSession(result.data);
  redirect(safeRedirectPath(redirectTo));
}
