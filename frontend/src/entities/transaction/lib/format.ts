import type { TransactionType } from "../model/types";

const amountFormat = new Intl.NumberFormat("ru-RU", { minimumFractionDigits: 2, maximumFractionDigits: 2 });
const dateFormat = new Intl.DateTimeFormat("ru-RU", { day: "numeric", month: "short", year: "numeric", timeZone: "UTC" });

/** Сумма со знаком по типу: «−1 499,90» для расхода, «+1 499,90» для дохода. */
export function formatAmount(amount: number, type: TransactionType): string {
  return `${type === "EXPENSE" ? "−" : "+"}${amountFormat.format(amount)}`;
}

/** Сумма без знака типа; отрицательная — с минусом: «1 499,90», «−250,00». */
export function formatMoney(amount: number): string {
  return amount < 0 ? `−${amountFormat.format(-amount)}` : amountFormat.format(amount);
}

/** Дата операции `YYYY-MM-DD` → «8 дек. 2026 г.» (без сдвига часового пояса). */
export function formatDate(date: string): string {
  return dateFormat.format(new Date(`${date}T00:00:00Z`));
}
