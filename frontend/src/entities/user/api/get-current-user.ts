import "server-only";

import { cache } from "react";
import { api, bearer } from "@/shared/api";
import type { User } from "../model/types";

/**
 * Текущий пользователь по токену; `null`, если токен недействителен (401).
 * `cache` — один запрос на рендер, даже если пользователя запрашивают и layout, и страница.
 */
export const getCurrentUser = cache(async (token: string): Promise<User | null> => {
  const { data, response } = await api.GET("/api/users/me", { headers: bearer(token), cache: "no-store" });
  if (response.status === 401) return null;
  if (!data) throw new Error(`GET /api/users/me: ${response.status}`);
  return data;
});
