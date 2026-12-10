/** Месяц в формате `YYYY-MM`. */
export type Month = string;

const MONTH = /^(\d{4})-(0[1-9]|1[0-2])$/;
const monthFormat = new Intl.DateTimeFormat("ru-RU", { month: "long", year: "numeric", timeZone: "UTC" });

function pad(value: number): string {
  return String(value).padStart(2, "0");
}

/** Текущий месяц по часам сервера. */
export function currentMonth(now = new Date()): Month {
  return `${now.getFullYear()}-${pad(now.getMonth() + 1)}`;
}

/** Месяц из query-параметра; некорректное или пустое значение — текущий месяц. */
export function parseMonth(value: string | string[] | undefined): Month {
  const single = Array.isArray(value) ? value[0] : value;
  return single && MONTH.test(single) ? single : currentMonth();
}

/** Первый и последний день месяца, `YYYY-MM-DD` включительно. */
export function monthRange(month: Month): { from: string; to: string } {
  const [year, monthIndex] = month.split("-").map(Number);
  const lastDay = new Date(Date.UTC(year, monthIndex, 0)).getUTCDate();
  return { from: `${month}-01`, to: `${month}-${pad(lastDay)}` };
}

/** Месяц на `delta` месяцев раньше (отрицательное) или позже (положительное). */
export function shiftMonth(month: Month, delta: number): Month {
  const [year, monthIndex] = month.split("-").map(Number);
  const date = new Date(Date.UTC(year, monthIndex - 1 + delta, 1));
  return `${date.getUTCFullYear()}-${pad(date.getUTCMonth() + 1)}`;
}

/** «Декабрь 2026». */
export function formatMonth(month: Month): string {
  const [year, monthIndex] = month.split("-").map(Number);
  const label = monthFormat.format(new Date(Date.UTC(year, monthIndex - 1, 1))).replace(/\s*г\.$/, "");
  return label.charAt(0).toUpperCase() + label.slice(1);
}
