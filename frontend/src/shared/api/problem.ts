import type { FieldValues } from "react-hook-form";
import type { FormActionResult } from "@/shared/lib/form";

/** Ошибка бекенда в формате RFC 9457 (`GlobalExceptionHandler`). В OpenAPI-схеме не описана. */
export type ProblemDetail = {
  type?: string;
  title?: string;
  status?: number;
  detail?: string;
  instance?: string;
  /** Ошибки валидации по полям запроса (400). */
  errors?: Record<string, string>;
};

export function isProblemDetail(value: unknown): value is ProblemDetail {
  return typeof value === "object" && value !== null && ("status" in value || "detail" in value);
}

/** Преобразует ответ-ошибку бекенда в результат для формы: ошибки полей + общее сообщение. */
export function problemToFormResult<T extends FieldValues>(
  error: unknown,
  fallback = "Не удалось выполнить запрос. Попробуйте ещё раз.",
): FormActionResult<T> {
  if (!isProblemDetail(error)) {
    return { formError: fallback };
  }
  if (error.errors && Object.keys(error.errors).length > 0) {
    return { fieldErrors: error.errors as FormActionResult<T>["fieldErrors"] };
  }
  return { formError: error.detail ?? error.title ?? fallback };
}
