import { ChevronLeft, ChevronRight, Pencil } from "lucide-react";
import Link from "next/link";
import { type Category, CategoryIcon } from "@/entities/category";
import {
  formatAmount,
  formatDate,
  type TransactionFilters as Filters,
  type TransactionPage,
  transactionFiltersQuery,
  transactionTypeLabels,
} from "@/entities/transaction";
import { DeleteTransactionButton } from "@/features/transaction/delete";
import { TransactionDialog } from "@/features/transaction/upsert";
import { routes } from "@/shared/config";
import { cn } from "@/shared/lib/utils";
import { Button } from "@/shared/ui/button";
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from "@/shared/ui/table";
import { TransactionFilters } from "./transaction-filters";

type TransactionListProps = {
  page: TransactionPage;
  categories: Category[];
  filters: Filters;
  /** Показывать форму фильтров над таблицей (по умолчанию — да). */
  showFilters?: boolean;
  /** Ссылка на страницу списка с номером `page`; по умолчанию — /transactions с текущими фильтрами. */
  pageHref?: (page: number) => string;
  /** Текст, когда транзакций нет совсем (без фильтров и на первой странице). */
  emptyText?: string;
};

/** Список транзакций с редактированием, удалением, постраничной навигацией и (необязательно) фильтрами. */
export function TransactionList({
  page,
  categories,
  filters,
  showFilters = true,
  pageHref = (target) => routes.transactions + transactionFiltersQuery({ ...filters, page: target }),
  emptyText = "Транзакций пока нет — добавьте первую.",
}: TransactionListProps) {
  const categoryById = new Map(categories.map((category) => [category.id, category]));
  const hasFilters = showFilters && Boolean(filters.from || filters.to || filters.categoryId || filters.type);

  return (
    <div className="flex flex-col gap-4">
      {showFilters && <TransactionFilters categories={categories} filters={filters} />}

      {page.items.length === 0 ? (
        <p className="rounded-lg border border-dashed px-4 py-10 text-center text-muted-foreground">
          {hasFilters || page.page > 0 ? "Под фильтр ничего не попало." : emptyText}
        </p>
      ) : (
        <Table>
          <TableHeader>
            <TableRow>
              <TableHead>Дата</TableHead>
              <TableHead>Категория</TableHead>
              <TableHead>Описание</TableHead>
              <TableHead className="text-right">Сумма</TableHead>
              <TableHead className="w-24">
                <span className="sr-only">Действия</span>
              </TableHead>
            </TableRow>
          </TableHeader>
          <TableBody>
            {page.items.map((transaction) => {
              const category = categoryById.get(transaction.categoryId);
              const amount = formatAmount(transaction.amount, transaction.type);
              const label = `${transactionTypeLabels[transaction.type]} ${amount} от ${formatDate(transaction.date)}`;
              return (
                <TableRow key={transaction.id}>
                  <TableCell className="whitespace-nowrap">{formatDate(transaction.date)}</TableCell>
                  <TableCell>
                    <span className="inline-flex items-center gap-2.5">
                      {category && <CategoryIcon icon={category.icon} color={category.color} className="size-7" />}
                      {category?.name ?? "—"}
                    </span>
                  </TableCell>
                  <TableCell className="max-w-64 truncate text-muted-foreground">{transaction.description}</TableCell>
                  <TableCell
                    className={cn(
                      "text-right font-semibold tabular-nums whitespace-nowrap",
                      transaction.type === "INCOME" ? "text-emerald-600" : "text-foreground",
                    )}
                  >
                    {amount}
                  </TableCell>
                  <TableCell>
                    <div className="flex justify-end">
                      <TransactionDialog
                        categories={categories}
                        transaction={transaction}
                        trigger={
                          <Button variant="ghost" size="icon" aria-label={`Изменить: ${label}`}>
                            <Pencil />
                          </Button>
                        }
                      />
                      <DeleteTransactionButton id={transaction.id} label={label} />
                    </div>
                  </TableCell>
                </TableRow>
              );
            })}
          </TableBody>
        </Table>
      )}

      {page.totalPages > 1 && (
        <nav aria-label="Страницы" className="flex items-center justify-between gap-2 text-sm text-muted-foreground">
          <span>
            Страница {page.page + 1} из {page.totalPages} · всего {page.totalElements}
          </span>
          <div className="flex gap-2">
            <PageLink href={pageHref(page.page - 1)} disabled={page.page === 0} label="Назад">
              <ChevronLeft />
            </PageLink>
            <PageLink href={pageHref(page.page + 1)} disabled={page.page + 1 >= page.totalPages} label="Вперёд">
              <ChevronRight />
            </PageLink>
          </div>
        </nav>
      )}
    </div>
  );
}

function PageLink({ href, disabled, label, children }: { href: string; disabled: boolean; label: string; children: React.ReactNode }) {
  if (disabled) {
    return (
      <Button variant="outline" size="icon" disabled aria-label={label}>
        {children}
      </Button>
    );
  }
  return (
    <Button asChild variant="outline" size="icon">
      <Link href={href} aria-label={label}>
        {children}
      </Link>
    </Button>
  );
}
