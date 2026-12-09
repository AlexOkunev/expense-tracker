"use server";

import { redirect } from "next/navigation";
import { clearSession } from "@/entities/session";
import { routes } from "@/shared/config";

/** Выход: токен stateless, поэтому достаточно удалить cookie. */
export async function logout(): Promise<void> {
  await clearSession();
  redirect(routes.login);
}
