import createClient from "openapi-fetch";
import type { paths } from "./schema";

/**
 * Типизированный API-клиент. Типы генерируются из OpenAPI бекенда: `npm run gen:api`.
 * В браузере запросы идут на тот же origin (/api/*) и проксируются Next.js на бекенд
 * (`src/proxy.ts` подставляет Authorization из httpOnly-cookie сессии);
 * на сервере (RSC / server actions) — напрямую на API_URL, токен передаётся явно через {@link bearer}.
 */
const baseUrl = typeof window === "undefined" ? (process.env.API_URL ?? "http://localhost:8080") : "";

export const api = createClient<paths>({ baseUrl });

/** Заголовок авторизации для серверных запросов к бекенду. */
export function bearer(token: string) {
  return { Authorization: `Bearer ${token}` };
}
