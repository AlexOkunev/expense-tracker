import { LogOut } from "lucide-react";
import { Button } from "@/shared/ui/button";
import { logout } from "../api/logout";

export function LogoutButton() {
  return (
    <form action={logout}>
      <Button type="submit" variant="outline" className="border-brand-red/40 text-accent-foreground hover:bg-accent">
        <LogOut />
        Выйти
      </Button>
    </form>
  );
}
