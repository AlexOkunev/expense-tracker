import { Pencil, Plus, Shapes } from "lucide-react";
import { redirect } from "next/navigation";
import { CategoryIcon } from "@/entities/category";
import { getCategories } from "@/entities/category/server";
import { getSessionToken } from "@/entities/session";
import { formatAmount, type TransactionType } from "@/entities/transaction";
import { getTransactionSummary } from "@/entities/transaction/server";
import { DeleteCategoryButton } from "@/features/category/delete";
import { CategoryDialog } from "@/features/category/upsert";
import { routes } from "@/shared/config";
import { currentMonth, monthRange } from "@/shared/lib/month";
import { getUserTimeZone } from "@/shared/lib/time-zone";
import { Button } from "@/shared/ui/button";
import { Card, CardContent } from "@/shared/ui/card";

/** Экран категорий: список с суммами за текущий месяц, создание, редактирование и удаление. */
export async function CategoriesPage() {
  const token = await getSessionToken();
  if (!token) redirect(routes.login);

  const month = currentMonth(await getUserTimeZone());
  const [categories, summary] = await Promise.all([
    getCategories(token),
    getTransactionSummary(token, monthRange(month)),
  ]);
  if (!categories || !summary) {
    // токен истёк или недействителен
    redirect(routes.login);
  }

  // суммы текущего месяца по категории: расход и доход отдельно
  const totals = new Map<string, Partial<Record<TransactionType, number>>>();
  for (const { categoryId, type, total } of summary.categories) {
    totals.set(categoryId, { ...totals.get(categoryId), [type]: total });
  }

  const addButton = (
    <Button className="font-bold shadow-md shadow-brand-red/25">
      <Plus />
      Добавить
    </Button>
  );

  return (
    <>
      <header className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-extrabold tracking-tight text-accent-foreground sm:text-3xl">Категории</h1>
          <p className="text-muted-foreground">Суммы — за текущий месяц.</p>
        </div>
        <CategoryDialog trigger={addButton} />
      </header>

      {categories.length === 0 ? (
        <Card className="border-dashed">
          <CardContent className="flex flex-col items-center gap-3 py-10 text-center">
            <span className="flex size-12 items-center justify-center rounded-2xl bg-secondary text-brand-orange">
              <Shapes className="size-6" />
            </span>
            <p className="font-bold">Категорий пока нет</p>
            <p className="max-w-sm text-sm text-muted-foreground">
              Создайте категории для расходов и доходов — например, «Продукты», «Транспорт», «Зарплата».
            </p>
            <CategoryDialog trigger={addButton} />
          </CardContent>
        </Card>
      ) : (
        <ul className="grid gap-3 sm:grid-cols-2 xl:grid-cols-3">
          {categories.map((category) => {
            const total = totals.get(category.id);
            return (
              <li key={category.id}>
                <Card className="gap-0 py-3">
                  <CardContent className="flex items-center gap-3 px-3">
                    <CategoryIcon icon={category.icon} color={category.color} className="size-11" />
                    <div className="min-w-0 flex-1">
                      <p className="truncate font-bold">{category.name}</p>
                      <p className="truncate text-sm tabular-nums text-muted-foreground">
                        {total ? (
                          <>
                            {total.EXPENSE !== undefined && <span>{formatAmount(total.EXPENSE, "EXPENSE")}</span>}
                            {total.EXPENSE !== undefined && total.INCOME !== undefined && " · "}
                            {total.INCOME !== undefined && (
                              <span className="text-emerald-600">{formatAmount(total.INCOME, "INCOME")}</span>
                            )}
                          </>
                        ) : (
                          "Нет операций"
                        )}
                      </p>
                    </div>
                    <div className="flex shrink-0">
                      <CategoryDialog
                        category={category}
                        trigger={
                          <Button variant="ghost" size="icon" aria-label={`Изменить категорию «${category.name}»`}>
                            <Pencil />
                          </Button>
                        }
                      />
                      <DeleteCategoryButton id={category.id} name={category.name} />
                    </div>
                  </CardContent>
                </Card>
              </li>
            );
          })}
        </ul>
      )}
    </>
  );
}
