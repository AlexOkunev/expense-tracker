import { Plus } from "lucide-react";
import Link from "next/link";
import type { Category } from "@/entities/category";
import { TransactionDialog } from "@/features/transaction/upsert";
import { routes } from "@/shared/config";
import { Button } from "@/shared/ui/button";

type NewTransactionButtonProps = {
  categories: Category[];
  /** Только иконка — для шапки на узком экране. */
  compact?: boolean;
};

/**
 * Кнопка «Новая транзакция» в меню. Без категорий транзакцию создать нельзя,
 * поэтому кнопка ведёт на экран категорий.
 */
export function NewTransactionButton({ categories, compact = false }: NewTransactionButtonProps) {
  if (categories.length === 0) {
    return compact ? (
      <Button
        asChild
        variant="outline"
        size="icon"
        className="size-8"
        aria-label="Новая транзакция: сначала создайте категорию"
        title="Сначала создайте категорию"
      >
        <Link href={routes.categories}>
          <Plus />
        </Link>
      </Button>
    ) : (
      <Button asChild variant="outline" className="w-full font-bold" title="Сначала создайте категорию">
        <Link href={routes.categories}>
          <Plus />
          Новая транзакция
        </Link>
      </Button>
    );
  }

  const trigger = compact ? (
    <Button size="icon" className="size-8 shadow-sm shadow-brand-red/25" aria-label="Новая транзакция" title="Новая транзакция">
      <Plus />
    </Button>
  ) : (
    <Button className="w-full font-bold shadow-md shadow-brand-red/25">
      <Plus />
      Новая транзакция
    </Button>
  );

  return <TransactionDialog categories={categories} trigger={trigger} />;
}
