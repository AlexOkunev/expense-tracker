import { z } from "zod";

// ограничения совпадают с RegisterRequest на бекенде
export const registerSchema = z
  .object({
    name: z.string().trim().min(1, "Введите имя").max(100, "Не длиннее 100 символов"),
    email: z.string().trim().max(254, "Не длиннее 254 символов").pipe(z.email("Некорректный email")),
    // BCrypt учитывает только первые 72 байта
    password: z.string().min(8, "Минимум 8 символов").max(72, "Не длиннее 72 символов"),
    confirmPassword: z.string(),
    // согласие проверяется только на фронте — бекенд его пока не хранит
    acceptTerms: z.boolean().refine((v) => v, "Нужно принять соглашение и политику"),
  })
  .refine((v) => v.password === v.confirmPassword, {
    path: ["confirmPassword"],
    message: "Пароли не совпадают",
  });

export type RegisterValues = z.infer<typeof registerSchema>;
