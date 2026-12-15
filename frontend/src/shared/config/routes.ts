export const routes = {
  home: "/",
  login: "/login",
  register: "/register",
  terms: "/terms",
  privacy: "/privacy",
  transactions: "/transactions",
  categories: "/categories",
} as const;

/** Страницы, доступные без сессии. */
export const publicRoutes: readonly string[] = [routes.login, routes.register, routes.terms, routes.privacy];

/** Query-параметр, в котором `proxy.ts` передаёт исходный путь на страницу входа. */
export const REDIRECT_PARAM = "from";
