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
