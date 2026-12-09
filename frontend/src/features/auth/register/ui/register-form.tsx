"use client";

import { zodResolver } from "@hookform/resolvers/zod";
import { AlertCircle } from "lucide-react";
import { useState, useTransition } from "react";
import Link from "next/link";
import { Controller, useForm } from "react-hook-form";
import { routes } from "@/shared/config";
import { applyFormResult } from "@/shared/lib/form";
import { Alert, AlertDescription } from "@/shared/ui/alert";
import { Button } from "@/shared/ui/button";
import { Checkbox } from "@/shared/ui/checkbox";
import { Field, FieldError, FieldGroup, FieldLabel } from "@/shared/ui/field";
import { InputField } from "@/shared/ui/input-field";
import { register } from "../api/register";
import { type RegisterValues, registerSchema } from "../model/schema";

export function RegisterForm({ redirectTo }: { redirectTo?: string }) {
  const [isPending, startTransition] = useTransition();
  const [formError, setFormError] = useState<string>();
  const form = useForm<RegisterValues>({
    resolver: zodResolver(registerSchema),
    defaultValues: { name: "", email: "", password: "", confirmPassword: "", acceptTerms: false },
  });

  const onSubmit = form.handleSubmit((values) => {
    setFormError(undefined);
    startTransition(async () => {
      // при успехе server action делает redirect и сюда не возвращается
      setFormError(applyFormResult(form, await register(values, redirectTo)));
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
        <InputField control={form.control} name="name" label="Имя" autoComplete="name" />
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
          autoComplete="new-password"
        />
        <InputField
          control={form.control}
          name="confirmPassword"
          label="Повторите пароль"
          type="password"
          autoComplete="new-password"
        />
        <Controller
          control={form.control}
          name="acceptTerms"
          render={({ field, fieldState }) => (
            <Field orientation="horizontal" data-invalid={fieldState.invalid} className="items-start">
              <Checkbox
                id="field-acceptTerms"
                name={field.name}
                checked={field.value}
                onCheckedChange={(checked) => field.onChange(checked === true)}
                onBlur={field.onBlur}
                ref={field.ref}
                aria-invalid={fieldState.invalid}
                className="mt-0.5"
              />
              <div className="flex flex-col gap-1.5">
                <FieldLabel htmlFor="field-acceptTerms" className="block leading-snug font-normal">
                  Я согласен с{" "}
                  <Link href={routes.terms} target="_blank" className="font-semibold text-primary underline underline-offset-2">
                    пользовательским соглашением
                  </Link>{" "}
                  и{" "}
                  <Link href={routes.privacy} target="_blank" className="font-semibold text-primary underline underline-offset-2">
                    политикой обработки персональных данных
                  </Link>
                </FieldLabel>
                {fieldState.invalid && <FieldError errors={[fieldState.error]} />}
              </div>
            </Field>
          )}
        />
        <Button type="submit" className="w-full font-bold shadow-md shadow-brand-red/25" disabled={isPending}>
          {isPending ? "Создаём аккаунт…" : "Зарегистрироваться"}
        </Button>
      </FieldGroup>
    </form>
  );
}
