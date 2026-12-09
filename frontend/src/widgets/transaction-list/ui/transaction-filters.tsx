import type { Category } from "@/entities/category";
import { type TransactionFilters as Filters, type TransactionType, transactionTypeLabels } from "@/entities/transaction";
import { routes } from "@/shared/config";
import { Button } from "@/shared/ui/button";
import { Input } from "@/shared/ui/input";
import { Label } from "@/shared/ui/label";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/shared/ui/select";

/** «Любой» в Select: Radix не разрешает пустое значение у пункта, а такой параметр страница игнорирует. */
const ANY = "all";

/** Фильтры списка — обычная GET-форма: состояние живёт в URL, клиентского стейта нет. */
export function TransactionFilters({ categories, filters }: { categories: Category[]; filters: Filters }) {
  return (
    <form method="get" action={routes.transactions} className="grid gap-3 sm:grid-cols-2 lg:grid-cols-[1fr_1fr_1.4fr_1fr_auto]">
      <div className="grid gap-1.5">
        <Label htmlFor="filter-from">С</Label>
        <Input id="filter-from" name="from" type="date" defaultValue={filters.from} className="h-9" />
      </div>
      <div className="grid gap-1.5">
        <Label htmlFor="filter-to">По</Label>
        <Input id="filter-to" name="to" type="date" defaultValue={filters.to} className="h-9" />
      </div>
      <div className="grid gap-1.5">
        <Label htmlFor="filter-category">Категория</Label>
        <Select name="categoryId" defaultValue={filters.categoryId ?? ANY}>
          <SelectTrigger id="filter-category" className="w-full">
            <SelectValue />
          </SelectTrigger>
          <SelectContent>
            <SelectItem value={ANY}>Все категории</SelectItem>
            {categories.map((category) => (
              <SelectItem key={category.id} value={category.id}>
                <span aria-hidden className="size-2.5 rounded-full" style={{ backgroundColor: category.color }} />
                {category.name}
              </SelectItem>
            ))}
          </SelectContent>
        </Select>
      </div>
      <div className="grid gap-1.5">
        <Label htmlFor="filter-type">Тип</Label>
        <Select name="type" defaultValue={filters.type ?? ANY}>
          <SelectTrigger id="filter-type" className="w-full">
            <SelectValue />
          </SelectTrigger>
          <SelectContent>
            <SelectItem value={ANY}>Все</SelectItem>
            {(Object.keys(transactionTypeLabels) as TransactionType[]).map((type) => (
              <SelectItem key={type} value={type}>
                {transactionTypeLabels[type]}
              </SelectItem>
            ))}
          </SelectContent>
        </Select>
      </div>
      <div className="flex items-end gap-2">
        <Button type="submit">Применить</Button>
        <Button asChild variant="ghost">
          <a href={routes.transactions}>Сбросить</a>
        </Button>
      </div>
    </form>
  );
}
