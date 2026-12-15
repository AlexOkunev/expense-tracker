import { z } from "zod";

// ограничения совпадают с CategoryRequest на бекенде
export const categorySchema = z.object({
  name: z.string().trim().min(1, "Введите название").max(50, "Не больше 50 символов"),
  color: z.string().regex(/^#[0-9A-Fa-f]{6}$/, "Выберите цвет"),
  icon: z
    .string()
    .max(50)
    .regex(/^[a-z0-9]+(-[a-z0-9]+)*$/, "Выберите иконку"),
});

export type CategoryValues = z.infer<typeof categorySchema>;
