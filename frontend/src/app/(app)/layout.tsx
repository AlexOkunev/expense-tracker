import { redirect } from "next/navigation";
import { getSessionToken } from "@/entities/session";
import { getCurrentUser } from "@/entities/user";
import { routes } from "@/shared/config";
import { AppShell } from "@/widgets/app-shell";

/** Общий каркас экранов после входа. Нет сессии или токен недействителен — на страницу входа. */
export default async function AppLayout({ children }: Readonly<{ children: React.ReactNode }>) {
  const token = await getSessionToken();
  const user = token ? await getCurrentUser(token) : null;
  if (!user) redirect(routes.login);

  return <AppShell user={user}>{children}</AppShell>;
}
