import { redirect } from "next/navigation";
import { getCategories } from "@/entities/category/server";
import { getSessionToken } from "@/entities/session";
import { getCurrentUser } from "@/entities/user";
import { routes } from "@/shared/config";
import { AppShell } from "@/widgets/app-shell";

/**
 * Общий каркас экранов после входа. Нет сессии или токен недействителен — на страницу входа.
 * Категории нужны кнопке «Новая транзакция» в меню; после их изменения server actions
 * обновляют этот layout (`revalidatePath(..., "layout")`).
 */
export default async function AppLayout({ children }: Readonly<{ children: React.ReactNode }>) {
  const token = await getSessionToken();
  if (!token) redirect(routes.login);

  const [user, categories] = await Promise.all([getCurrentUser(token), getCategories(token)]);
  if (!user || !categories) redirect(routes.login);

  return (
    <AppShell user={user} categories={categories}>
      {children}
    </AppShell>
  );
}
