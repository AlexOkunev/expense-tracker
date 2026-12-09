import "server-only";

import { api, bearer } from "@/shared/api";
import type { User } from "../model/types";

/** Текущий пользователь по токену; `null`, если токен недействителен (401). */
export async function getCurrentUser(token: string): Promise<User | null> {
  const { data, response } = await api.GET("/api/users/me", { headers: bearer(token), cache: "no-store" });
  if (response.status === 401) return null;
  if (!data) throw new Error(`GET /api/users/me: ${response.status}`);
  return data;
}
