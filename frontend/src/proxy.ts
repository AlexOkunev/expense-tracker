import { type NextRequest, NextResponse } from "next/server";
import { SESSION_COOKIE } from "@/entities/session";
import { publicRoutes, REDIRECT_PARAM, routes } from "@/shared/config";

/**
 * 1. /api/* (rewrite на бекенд в next.config.ts): подставляет `Authorization: Bearer <token>`
 *    из httpOnly-cookie, чтобы клиентские запросы через `api` были авторизованы.
 * 2. Страницы: без cookie сессии — redirect на /login?from=<путь>. Это лишь оптимистичная проверка;
 *    валидность токена проверяет бекенд (RSC получает 401 → redirect на вход).
 */
export function proxy(request: NextRequest) {
  const { pathname, search } = request.nextUrl;
  const token = request.cookies.get(SESSION_COOKIE)?.value;

  if (pathname.startsWith("/api/")) {
    if (!token || request.headers.has("authorization")) return NextResponse.next();
    const headers = new Headers(request.headers);
    headers.set("authorization", `Bearer ${token}`);
    return NextResponse.next({ request: { headers } });
  }

  if (!token && !publicRoutes.includes(pathname)) {
    const url = new URL(routes.login, request.url);
    if (pathname !== routes.home) url.searchParams.set(REDIRECT_PARAM, pathname + search);
    return NextResponse.redirect(url);
  }

  return NextResponse.next();
}

export const config = {
  // всё, кроме статики Next.js и файлов с расширением
  matcher: ["/((?!_next/static|_next/image|.*\\.[\\w]+$).*)"],
};
