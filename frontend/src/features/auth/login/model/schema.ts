import { z } from "zod";

// ограничения совпадают с LoginRequest на бекенде
export const loginSchema = z.object({
  email: z.string().trim().min(1, "Введите email"),
  password: z.string().min(1, "Введите пароль"),
});

export type LoginValues = z.infer<typeof loginSchema>;
