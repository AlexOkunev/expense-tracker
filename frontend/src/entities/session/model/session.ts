import "server-only";

import { cookies } from "next/headers";
import type { components } from "@/shared/api";
import { SESSION_COOKIE } from "./constants";

type AuthResponse = components["schemas"]["AuthResponse"];

/**
 * Сохраняет access-токен в httpOnly-cookie — JS в браузере его не видит.
 * Cookie живёт ровно столько, сколько токен (refresh-токенов у бекенда нет).
 */
export async function setSession({ accessToken, expiresAt }: AuthResponse): Promise<void> {
  if (!accessToken) {
    throw new Error("Бекенд не вернул accessToken");
  }
  (await cookies()).set(SESSION_COOKIE, accessToken, {
    httpOnly: true,
    secure: process.env.NODE_ENV === "production",
    sameSite: "lax",
    path: "/",
    expires: expiresAt ? new Date(expiresAt) : undefined,
  });
}

export async function getSessionToken(): Promise<string | undefined> {
  return (await cookies()).get(SESSION_COOKIE)?.value;
}

export async function clearSession(): Promise<void> {
  (await cookies()).delete(SESSION_COOKIE);
}
