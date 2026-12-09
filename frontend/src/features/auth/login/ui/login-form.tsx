"use client";

import { zodResolver } from "@hookform/resolvers/zod";
import { AlertCircle } from "lucide-react";
import { useState, useTransition } from "react";
import { useForm } from "react-hook-form";
import { applyFormResult } from "@/shared/lib/form";
import { Alert, AlertDescription } from "@/shared/ui/alert";
import { Button } from "@/shared/ui/button";
import { FieldGroup } from "@/shared/ui/field";
import { InputField } from "@/shared/ui/input-field";
import { login } from "../api/login";
import { type LoginValues, loginSchema } from "../model/schema";

export function LoginForm({ redirectTo }: { redirectTo?: string }) {
  const [isPending, startTransition] = useTransition();
  const [formError, setFormError] = useState<string>();
  const form = useForm<LoginValues>({
    resolver: zodResolver(loginSchema),
    defaultValues: { email: "", password: "" },
  });

  const onSubmit = form.handleSubmit((values) => {
    setFormError(undefined);
    startTransition(async () => {
      // при успехе server action делает redirect и сюда не возвращается
      setFormError(applyFormResult(form, await login(values, redirectTo)));
    });
  });

  return (
    <form onSubmit={onSubmit} noValidate>
      <FieldGroup>
        {formError && (
          <Alert variant="destructive">
            <AlertCircle />
            <AlertDescription>{formError}</AlertDescription>
          </Alert>
        )}
        <InputField
          control={form.control}
          name="email"
          label="Email"
          type="email"
          autoComplete="email"
          placeholder="you@example.com"
        />
        <InputField
          control={form.control}
          name="password"
          label="Пароль"
          type="password"
          autoComplete="current-password"
        />
        <Button type="submit" className="w-full font-bold shadow-md shadow-brand-red/25" disabled={isPending}>
          {isPending ? "Входим…" : "Войти"}
        </Button>
      </FieldGroup>
    </form>
  );
}
