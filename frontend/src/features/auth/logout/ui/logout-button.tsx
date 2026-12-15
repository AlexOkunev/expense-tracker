import { LogOut } from "lucide-react";
import { Button } from "@/shared/ui/button";
import { logout } from "../api/logout";

/** Кнопка выхода; `compact` — только иконка (подпись остаётся для скринридеров и в подсказке). */
export function LogoutButton({ compact = false }: { compact?: boolean }) {
  return (
    <form action={logout}>
      {compact ? (
        <Button type="submit" variant="ghost" size="icon" aria-label="Выйти" title="Выйти">
          <LogOut />
        </Button>
      ) : (
        <Button type="submit" variant="outline" className="border-brand-red/40 text-accent-foreground hover:bg-accent">
          <LogOut />
          Выйти
        </Button>
      )}
    </form>
  );
}
