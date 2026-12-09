import type { FieldValues, Path, UseFormReturn } from "react-hook-form";

/** Результат server action формы: ошибки конкретных полей и/или общая ошибка. Успех обычно — redirect. */
export type FormActionResult<T extends FieldValues> = {
  formError?: string;
  fieldErrors?: Partial<Record<Path<T>, string>>;
};

/** Проставляет ошибки полей из ответа сервера в react-hook-form; возвращает общую ошибку формы. */
export function applyFormResult<T extends FieldValues>(
  form: UseFormReturn<T>,
  result: FormActionResult<T> | undefined,
): string | undefined {
  if (!result) return undefined;
  for (const [name, message] of Object.entries(result.fieldErrors ?? {})) {
    form.setError(name as Path<T>, { type: "server", message: message as string });
  }
  return result.formError;
}

/** Первые сообщения из `z.flattenError(...).fieldErrors` в формате {@link FormActionResult}. */
export function firstFieldErrors<T extends FieldValues>(
  fieldErrors: Partial<Record<string, string[]>>,
): FormActionResult<T> {
  const result: Record<string, string> = {};
  for (const [name, messages] of Object.entries(fieldErrors)) {
    if (messages?.[0]) result[name] = messages[0];
  }
  return { fieldErrors: result as FormActionResult<T>["fieldErrors"] };
}
