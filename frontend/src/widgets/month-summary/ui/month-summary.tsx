import { ArrowDownRight, ArrowUpRight, type LucideIcon, Wallet } from "lucide-react";
import { type Category, CategoryIcon } from "@/entities/category";
import { formatMoney, type TransactionSummary } from "@/entities/transaction";
import { cn } from "@/shared/lib/utils";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/shared/ui/card";

/** Сколько категорий расходов показать отдельно; остальные сворачиваются в «Остальное». */
const TOP_CATEGORIES = 5;

const percentFormat = new Intl.NumberFormat("ru-RU", { style: "percent", maximumFractionDigits: 0 });

type MonthSummaryProps = {
  summary: TransactionSummary;
  categories: Category[];
};

/** Итоги месяца: доходы, расходы, баланс и на что ушли деньги. */
export function MonthSummary({ summary, categories }: MonthSummaryProps) {
  return (
    <div className="grid gap-4 lg:grid-cols-[1fr_1.15fr]">
      <div className="grid gap-4 sm:grid-cols-3 lg:grid-cols-1">
        <StatCard
          label="Доходы"
          value={summary.income}
          icon={ArrowUpRight}
          tone="text-emerald-600 bg-emerald-500/10"
        />
        <StatCard label="Расходы" value={summary.expense} icon={ArrowDownRight} tone="text-primary bg-primary/10" />
        <StatCard
          label="Баланс"
          value={summary.balance}
          icon={Wallet}
          tone="text-brand-orange bg-brand-orange/10"
          valueClassName={summary.balance < 0 ? "text-destructive" : undefined}
          hint={`${summary.count} ${pluralTransactions(summary.count)}`}
        />
      </div>
      <ExpensesByCategory summary={summary} categories={categories} />
    </div>
  );
}

type StatCardProps = {
  label: string;
  value: number;
  icon: LucideIcon;
  tone: string;
  valueClassName?: string;
  hint?: string;
};

function StatCard({ label, value, icon: Icon, tone, valueClassName, hint }: StatCardProps) {
  return (
    <Card className="gap-0 py-4">
      <CardContent className="flex items-center gap-4 px-4">
        <span aria-hidden className={cn("flex size-11 shrink-0 items-center justify-center rounded-xl", tone)}>
          <Icon className="size-5" strokeWidth={2.4} />
        </span>
        <div className="min-w-0">
          <p className="text-sm text-muted-foreground">{label}</p>
          <p className={cn("truncate text-2xl font-extrabold tabular-nums tracking-tight", valueClassName)}>
            {formatMoney(value)}
          </p>
          {hint && <p className="text-xs text-muted-foreground">{hint}</p>}
        </div>
      </CardContent>
    </Card>
  );
}

function ExpensesByCategory({ summary, categories }: MonthSummaryProps) {
  const categoryById = new Map(categories.map((category) => [category.id, category]));
  const expenses = summary.categories.filter((total) => total.type === "EXPENSE");
  const top = expenses.slice(0, TOP_CATEGORIES);
  const rest = expenses.slice(TOP_CATEGORIES).reduce((sum, total) => sum + total.total, 0);
  const share = (amount: number) => (summary.expense > 0 ? amount / summary.expense : 0);

  return (
    <Card className="gap-4">
      <CardHeader>
        <CardTitle>Расходы по категориям</CardTitle>
        <CardDescription>На что ушли деньги в этом месяце</CardDescription>
      </CardHeader>
      <CardContent>
        {expenses.length === 0 ? (
          <p className="rounded-lg border border-dashed px-4 py-8 text-center text-sm text-muted-foreground">
            Расходов за месяц нет.
          </p>
        ) : (
          <ul className="flex flex-col gap-3.5">
            {top.map((total) => {
              const category = categoryById.get(total.categoryId);
              return (
                <CategoryRow
                  key={total.categoryId}
                  name={category?.name ?? "Без категории"}
                  color={category?.color ?? "#6F6E77"}
                  icon={category?.icon ?? "tag"}
                  amount={total.total}
                  share={share(total.total)}
                />
              );
            })}
            {rest > 0 && <CategoryRow name="Остальное" color="#6F6E77" icon="tag" amount={rest} share={share(rest)} />}
          </ul>
        )}
      </CardContent>
    </Card>
  );
}

type CategoryRowProps = { name: string; color: string; icon: string; amount: number; share: number };

function CategoryRow({ name, color, icon, amount, share }: CategoryRowProps) {
  return (
    <li className="flex items-center gap-3">
      <CategoryIcon icon={icon} color={color} />
      <div className="min-w-0 flex-1">
        <div className="flex items-baseline justify-between gap-2 text-sm">
          <span className="truncate font-semibold">{name}</span>
          <span className="shrink-0 tabular-nums">
            {formatMoney(amount)}{" "}
            <span className="text-muted-foreground">· {percentFormat.format(share)}</span>
          </span>
        </div>
        <div
          className="mt-1.5 h-2 overflow-hidden rounded-full bg-muted"
          role="meter"
          aria-label={name}
          aria-valuemin={0}
          aria-valuemax={100}
          aria-valuenow={Math.round(share * 100)}
        >
          <div className="h-full rounded-full" style={{ width: `${Math.max(share * 100, 2)}%`, backgroundColor: color }} />
        </div>
      </div>
    </li>
  );
}

const pluralRules = new Intl.PluralRules("ru-RU");
const transactionWords: Record<string, string> = { one: "транзакция", few: "транзакции", many: "транзакций" };

function pluralTransactions(count: number): string {
  return transactionWords[pluralRules.select(count)] ?? "транзакции";
}
