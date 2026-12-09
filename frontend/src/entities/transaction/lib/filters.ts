import type { TransactionFilters, TransactionType } from "../model/types";

type SearchParams = Record<string, string | string[] | undefined>;

const DATE = /^\d{4}-\d{2}-\d{2}$/;
const OBJECT_ID = /^[0-9a-f]{24}$/;
const TYPES: readonly TransactionType[] = ["EXPENSE", "INCOME"];

function single(value: string | string[] | undefined): string | undefined {
  return Array.isArray(value) ? value[0] : value || undefined;
}

/** Фильтры из query-строки страницы. Некорректные значения отбрасываются, а не превращаются в ошибку 400. */
export function parseTransactionFilters(searchParams: SearchParams): TransactionFilters {
  const from = single(searchParams.from);
  const to = single(searchParams.to);
  const categoryId = single(searchParams.categoryId);
  const type = single(searchParams.type);
  const page = Number(single(searchParams.page));

  const filters: TransactionFilters = {
    from: from && DATE.test(from) ? from : undefined,
    to: to && DATE.test(to) ? to : undefined,
    categoryId: categoryId && OBJECT_ID.test(categoryId) ? categoryId : undefined,
    type: TYPES.find((t) => t === type),
    page: Number.isInteger(page) && page > 0 ? page : undefined,
  };
  // перепутанный период — меняем местами, иначе бекенд ответит 400
  if (filters.from && filters.to && filters.from > filters.to) {
    [filters.from, filters.to] = [filters.to, filters.from];
  }
  return filters;
}

/** Query-строка для ссылки на список с этими фильтрами (пустые значения не попадают в URL). */
export function transactionFiltersQuery(filters: TransactionFilters): string {
  const params = new URLSearchParams();
  for (const [key, value] of Object.entries(filters)) {
    if (value !== undefined && value !== "" && !(key === "page" && value === 0)) params.set(key, String(value));
  }
  const query = params.toString();
  return query ? `?${query}` : "";
}
