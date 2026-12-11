"use client";

import { AlertCircle, RotateCw } from "lucide-react";
import { Button } from "@/shared/ui/button";
import { Card, CardContent } from "@/shared/ui/card";

/** Ошибка экрана внутри каркаса: меню и выход остаются доступны. */
export default function AppError({ reset }: { error: Error & { digest?: string }; reset: () => void }) {
  return (
    <Card className="border-destructive/40">
      <CardContent className="flex flex-col items-center gap-3 py-10 text-center">
        <span className="flex size-12 items-center justify-center rounded-2xl bg-destructive/10 text-destructive">
          <AlertCircle className="size-6" />
        </span>
        <p className="font-bold">Не удалось загрузить данные</p>
        <p className="max-w-sm text-sm text-muted-foreground">
          Сервер временно недоступен или ответил ошибкой. Попробуйте ещё раз через несколько секунд.
        </p>
        <Button onClick={reset}>
          <RotateCw />
          Повторить
        </Button>
      </CardContent>
    </Card>
  );
}
