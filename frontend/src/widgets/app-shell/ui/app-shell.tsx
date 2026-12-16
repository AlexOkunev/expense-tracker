import Link from "next/link";
import type { Category } from "@/entities/category";
import { type User, UserAvatar } from "@/entities/user";
import { LogoutButton } from "@/features/auth/logout";
import { routes } from "@/shared/config";
import { BrandMark } from "@/shared/ui/brand-mark";
import { AppNav } from "./app-nav";
import { NewTransactionButton } from "./new-transaction-button";

type AppShellProps = {
  user: User;
  /** Категории пользователя — для кнопки «Новая транзакция»; `undefined` — не загрузились, кнопки нет. */
  categories: Category[] | undefined;
  children: React.ReactNode;
};

/**
 * Каркас экранов после входа: боковая панель (логотип, «Новая транзакция», разделы, профиль) и область контента.
 * На узком экране панель становится шапкой с разделами в строку.
 */
export function AppShell({ user, categories, children }: AppShellProps) {
  const name = user.name ?? "";
  return (
    <div className="min-h-dvh bg-muted/40 md:grid md:grid-cols-[16rem_1fr]">
      <aside className="sticky top-0 z-20 flex flex-col gap-3 border-b bg-background/95 p-3 backdrop-blur md:h-dvh md:gap-6 md:border-r md:border-b-0 md:p-4">
        <div className="flex items-center justify-between gap-2">
          <Link href={routes.home} className="flex items-center gap-2.5 rounded-lg">
            <BrandMark className="size-9 rounded-lg [&_svg]:size-5" />
            <span className="text-lg font-extrabold tracking-tight text-accent-foreground">Трекер расходов</span>
          </Link>
          {/* на узком экране кнопка и профиль сворачиваются до иконок */}
          <div className="flex items-center gap-1 md:hidden">
            {categories && <NewTransactionButton categories={categories} compact />}
            <UserAvatar name={name} className="size-8 text-xs" />
            <LogoutButton compact />
          </div>
        </div>

        {categories && (
          <div className="hidden md:block">
            <NewTransactionButton categories={categories} />
          </div>
        )}

        <AppNav />

        <section
          aria-label="Профиль"
          className="mt-auto hidden items-center gap-3 rounded-xl border bg-card p-3 md:flex"
        >
          <UserAvatar name={name} />
          <div className="min-w-0 flex-1">
            <p className="truncate font-bold">{name}</p>
            <p className="truncate text-xs text-muted-foreground">{user.email}</p>
          </div>
          <LogoutButton compact />
        </section>
      </aside>

      <main className="mx-auto flex w-full max-w-6xl min-w-0 flex-col gap-6 p-4 sm:p-6 lg:p-8">{children}</main>
    </div>
  );
}
