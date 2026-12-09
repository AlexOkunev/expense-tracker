import { ArrowLeft, Plus } from "lucide-react";
import Link from "next/link";
import { redirect } from "next/navigation";
import { getCategories } from "@/entities/category";
import { getSessionToken } from "@/entities/session";
import { parseTransactionFilters } from "@/entities/transaction";
import { getTransactions } from "@/entities/transaction/server";
import { TransactionDialog } from "@/features/transaction/upsert";
import { routes } from "@/shared/config";
import { Button } from "@/shared/ui/button";
import { Card, CardContent } from "@/shared/ui/card";
import { TransactionList } from "@/widgets/transaction-list";

type TransactionsPageProps = {
  searchParams: Promise<Record<string, string | string[] | undefined>>;
};

export async function TransactionsPage({ searchParams }: TransactionsPageProps) {
  const token = await getSessionToken();
  if (!token) redirect(routes.login);

  const filters = parseTransactionFilters(await searchParams);
  const [categories, page] = await Promise.all([getCategories(token), getTransactions(token, filters)]);
  if (!categories || !page) {
    // токен истёк или недействителен
    redirect(routes.login);
  }

  return (
    <main className="mx-auto flex min-h-dvh w-full max-w-5xl flex-col gap-6 p-4 sm:p-8">
      <header className="flex flex-wrap items-center justify-between gap-4">
        <div className="flex items-center gap-2">
          <Button asChild variant="ghost" size="icon" aria-label="На главную">
            <Link href={routes.home}>
              <ArrowLeft />
            </Link>
          </Button>
          <h1 className="text-2xl font-extrabold tracking-tight text-accent-foreground">Транзакции</h1>
        </div>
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
      </header>

      <Card>
        <CardContent>
          {categories.length === 0 ? (
            <p className="py-10 text-center text-muted-foreground">
              Сначала нужна хотя бы одна категория — создайте её через API (экрана категорий пока нет).
            </p>
          ) : (
            <TransactionList page={page} categories={categories} filters={filters} />
          )}
        </CardContent>
      </Card>
    </main>
  );
}
