"use server";

import { redirect } from "next/navigation";
import { z } from "zod";
import { setSession } from "@/entities/session";
import { api, problemToFormResult } from "@/shared/api";
import { firstFieldErrors, type FormActionResult } from "@/shared/lib/form";
import { safeRedirectPath } from "@/shared/lib/url";
import { type LoginValues, loginSchema } from "../model/schema";

/** Вход: при успехе кладёт токен в cookie и делает redirect, иначе возвращает ошибки для формы. */
export async function login(values: LoginValues, redirectTo?: string): Promise<FormActionResult<LoginValues>> {
  const parsed = loginSchema.safeParse(values);
  if (!parsed.success) {
    return firstFieldErrors(z.flattenError(parsed.error).fieldErrors);
  }

  let result;
  try {
    result = await api.POST("/api/auth/login", { body: parsed.data });
  } catch {
    return { formError: "Сервер недоступен. Попробуйте позже." };
  }
  if (!result.data) {
    return problemToFormResult(result.error);
  }

  await setSession(result.data);
  redirect(safeRedirectPath(redirectTo));
}
