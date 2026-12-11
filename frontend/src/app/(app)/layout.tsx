import { redirect } from "next/navigation";
import { getCategories } from "@/entities/category/server";
import { getSessionToken } from "@/entities/session";
import { getCurrentUser } from "@/entities/user";
import { routes } from "@/shared/config";
import { TimeZoneSync } from "@/shared/ui/time-zone-sync";
import { AppShell } from "@/widgets/app-shell";

/**
 * Общий каркас экранов после входа. Нет сессии или токен недействителен — на страницу входа.
 * Категории нужны кнопке «Новая транзакция» в меню; после их изменения server actions
 * обновляют этот layout (`revalidatePath(..., "layout")`). Сбой загрузки категорий не роняет
 * каркас: кнопка просто скрывается, а экран сам покажет ошибку через `error.tsx`.
 */
export default async function AppLayout({ children }: Readonly<{ children: React.ReactNode }>) {
  const token = await getSessionToken();
  if (!token) redirect(routes.login);

  const [user, categories] = await Promise.all([
    getCurrentUser(token),
    getCategories(token).catch(() => undefined),
  ]);
  if (!user || categories === null) redirect(routes.login);

  return (
    <AppShell user={user} categories={categories}>
      <TimeZoneSync />
      {children}
    </AppShell>
  );
}
