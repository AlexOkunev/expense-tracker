import { Plus } from "lucide-react";
import Link from "next/link";
import { redirect } from "next/navigation";
import { getCategories } from "@/entities/category/server";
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
    <>
      <header className="flex flex-wrap items-center justify-between gap-4">
        <h1 className="text-2xl font-extrabold tracking-tight text-accent-foreground sm:text-3xl">Транзакции</h1>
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
              Сначала нужна хотя бы одна категория —{" "}
              <Link href={routes.categories} className="font-semibold text-primary underline-offset-4 hover:underline">
                создайте её
              </Link>
              .
            </p>
          ) : (
            <TransactionList page={page} categories={categories} filters={filters} />
          )}
        </CardContent>
      </Card>
    </>
  );
}
