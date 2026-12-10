import { ChevronLeft, ChevronRight } from "lucide-react";
import Link from "next/link";
import { routes } from "@/shared/config";
import { currentMonth, formatMonth, type Month, shiftMonth } from "@/shared/lib/month";
import { Button } from "@/shared/ui/button";

function monthHref(month: Month): string {
  return month === currentMonth() ? routes.home : `${routes.home}?month=${month}`;
}

/** Переключение месяца главного экрана ссылками: состояние живёт в URL (`?month=YYYY-MM`). */
export function MonthSwitcher({ month }: { month: Month }) {
  const isCurrent = month === currentMonth();
  return (
    <div className="flex items-center gap-1 rounded-xl border bg-card p-1 shadow-xs">
      <Button asChild variant="ghost" size="icon" className="size-8">
        <Link href={monthHref(shiftMonth(month, -1))} aria-label="Предыдущий месяц">
          <ChevronLeft />
        </Link>
      </Button>
      <span className="min-w-36 text-center text-sm font-bold" aria-live="polite">
        {formatMonth(month)}
      </span>
      {isCurrent ? (
        <Button variant="ghost" size="icon" className="size-8" disabled aria-label="Следующий месяц">
          <ChevronRight />
        </Button>
      ) : (
        <Button asChild variant="ghost" size="icon" className="size-8">
          <Link href={monthHref(shiftMonth(month, 1))} aria-label="Следующий месяц">
            <ChevronRight />
          </Link>
        </Button>
      )}
    </div>
  );
}
