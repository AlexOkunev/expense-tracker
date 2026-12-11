"use client";

import { AlertCircle, RotateCw } from "lucide-react";
import { LogoutButton } from "@/features/auth/logout";
import { Button } from "@/shared/ui/button";

/** Ошибка вне каркаса (например, не загрузился профиль): повтор и выход, чтобы не застрять. */
export default function RootError({ reset }: { error: Error & { digest?: string }; reset: () => void }) {
  return (
    <main className="flex min-h-dvh flex-col items-center justify-center gap-3 p-6 text-center">
      <span className="flex size-12 items-center justify-center rounded-2xl bg-destructive/10 text-destructive">
        <AlertCircle className="size-6" />
      </span>
      <h1 className="text-xl font-extrabold">Что-то пошло не так</h1>
      <p className="max-w-sm text-sm text-muted-foreground">
        Сервер временно недоступен или ответил ошибкой. Попробуйте ещё раз или выйдите из аккаунта.
      </p>
      <div className="flex items-center gap-2">
        <Button onClick={reset}>
          <RotateCw />
          Повторить
        </Button>
        <LogoutButton />
      </div>
    </main>
  );
}
