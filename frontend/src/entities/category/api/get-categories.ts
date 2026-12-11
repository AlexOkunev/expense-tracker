import "server-only";

import { cache } from "react";
import { api, bearer } from "@/shared/api";
import type { Category } from "../model/types";

/**
 * Категории пользователя, отсортированные по имени; `null`, если токен недействителен (401).
 * `cache` — один запрос на рендер, даже если категории нужны и layout, и странице.
 */
export const getCategories = cache(async (token: string): Promise<Category[] | null> => {
  const { data, response } = await api.GET("/api/categories", { headers: bearer(token), cache: "no-store" });
  if (response.status === 401) return null;
  if (!data) throw new Error(`GET /api/categories: ${response.status}`);
  return data as Category[];
});
