import type { components } from "@/shared/api";

type TransactionView = components["schemas"]["TransactionView"];

export type TransactionType = components["schemas"]["TransactionRequest"]["type"];

/** Транзакция пользователя. Все поля, кроме описания, бекенд отдаёт всегда. */
export type Transaction = Required<Omit<TransactionView, "description">> & Pick<TransactionView, "description">;

export type TransactionPage = {
  items: Transaction[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
};

/** Сумма транзакций одного типа в одной категории за период. */
export type CategoryTotal = Required<components["schemas"]["CategoryTotal"]>;

/** Итоги за период: доходы, расходы, баланс и разбивка по категориям (от большей суммы к меньшей). */
export type TransactionSummary = Required<Omit<components["schemas"]["TransactionSummary"], "categories">> & {
  categories: CategoryTotal[];
};

/** Фильтры списка; отсутствующее поле — фильтр не применяется. */
export type TransactionFilters = {
  from?: string;
  to?: string;
  categoryId?: string;
  type?: TransactionType;
  /** Номер страницы с нуля. */
  page?: number;
};

export const transactionTypeLabels: Record<TransactionType, string> = {
  EXPENSE: "Расход",
  INCOME: "Доход",
};
