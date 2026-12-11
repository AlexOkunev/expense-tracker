import { ArrowRight, Plus, Shapes } from "lucide-react";
import Link from "next/link";
import { redirect } from "next/navigation";
import { getCategories } from "@/entities/category/server";
import { getSessionToken } from "@/entities/session";
import { parseTransactionFilters } from "@/entities/transaction";
import { getTransactionSummary, getTransactions } from "@/entities/transaction/server";
import { getCurrentUser } from "@/entities/user";
import { TransactionDialog } from "@/features/transaction/upsert";
import { routes } from "@/shared/config";
import { currentMonth, formatMonth, monthRange, parseMonth } from "@/shared/lib/month";
import { getUserTimeZone } from "@/shared/lib/time-zone";
import { Button } from "@/shared/ui/button";
import { Card, CardAction, CardContent, CardDescription, CardHeader, CardTitle } from "@/shared/ui/card";
import { MonthSummary } from "@/widgets/month-summary";
import { TransactionList } from "@/widgets/transaction-list";
import { MonthSwitcher } from "./month-switcher";

type HomePageProps = {
  searchParams: Promise<Record<string, string | string[] | undefined>>;
};

/** Главный экран: итоги выбранного месяца и его транзакции по страницам. */
export async function HomePage({ searchParams }: HomePageProps) {
  const token = await getSessionToken();
  if (!token) redirect(routes.login);

  const params = await searchParams;
  const current = currentMonth(await getUserTimeZone());
  const month = parseMonth(params.month, current);
  const period = monthRange(month);
  const { page } = parseTransactionFilters(params);

  const [user, categories, summary, transactions] = await Promise.all([
    getCurrentUser(token),
    getCategories(token),
    getTransactionSummary(token, period),
    getTransactions(token, { ...period, page }),
  ]);
  if (!user || !categories || !summary || !transactions) {
    // токен истёк или недействителен
    redirect(routes.login);
  }

  const pageHref = (target: number) => {
    const query = new URLSearchParams();
    if (month !== current) query.set("month", month);
    if (target > 0) query.set("page", String(target));
    const search = query.toString();
    return search ? `${routes.home}?${search}` : routes.home;
  };

  return (
    <>
      <header className="flex flex-wrap items-end justify-between gap-4">
        <div>
          <h1 className="text-2xl font-extrabold tracking-tight text-accent-foreground sm:text-3xl">
            Привет, {user.name}!
          </h1>
          <p className="text-muted-foreground">Вот как обстоят дела с деньгами.</p>
        </div>
        <div className="flex flex-wrap items-center gap-2">
          <MonthSwitcher month={month} current={current} />
          {categories.length > 0 && (
            <TransactionDialog
              categories={categories}
              trigger={
                <Button className="font-bold shadow-md shadow-brand-red/25">
                  <Plus />
                  Добавить
                </Button>
              }
            />
          )}
        </div>
      </header>

      {categories.length === 0 && (
        <Card className="border-dashed border-brand-orange/50 bg-secondary/50">
          <CardContent className="flex flex-col items-start gap-3 sm:flex-row sm:items-center sm:justify-between">
            <div className="flex items-center gap-3">
              <span className="flex size-10 items-center justify-center rounded-xl bg-brand-orange/15 text-brand-orange">
                <Shapes className="size-5" />
              </span>
              <div>
                <p className="font-bold">Начните с категорий</p>
                <p className="text-sm text-muted-foreground">
                  Продукты, транспорт, зарплата — у каждой транзакции есть категория.
                </p>
              </div>
            </div>
            <Button asChild>
              <Link href={routes.categories}>
                Создать категорию
                <ArrowRight />
              </Link>
            </Button>
          </CardContent>
        </Card>
      )}

      <MonthSummary summary={summary} categories={categories} />

      <Card>
        <CardHeader>
          <CardTitle>Транзакции</CardTitle>
          <CardDescription>{formatMonth(month)}</CardDescription>
          <CardAction>
            <Button asChild variant="ghost" size="sm">
              <Link href={routes.transactions}>
                Все транзакции
                <ArrowRight />
              </Link>
            </Button>
          </CardAction>
        </CardHeader>
        <CardContent>
          <TransactionList
            page={transactions}
            categories={categories}
            filters={period}
            showFilters={false}
            pageHref={pageHref}
            emptyText="В этом месяце транзакций нет."
          />
        </CardContent>
      </Card>
    </>
  );
}
