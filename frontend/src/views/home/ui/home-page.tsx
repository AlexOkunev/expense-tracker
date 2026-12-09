import { ArrowRight } from "lucide-react";
import Link from "next/link";
import { redirect } from "next/navigation";
import { getSessionToken } from "@/entities/session";
import { getCurrentUser } from "@/entities/user";
import { LogoutButton } from "@/features/auth/logout";
import { routes } from "@/shared/config";
import { BrandMark } from "@/shared/ui/brand-mark";
import { Button } from "@/shared/ui/button";
import { Card, CardContent } from "@/shared/ui/card";
import { WarmBackdrop } from "@/shared/ui/warm-backdrop";

export async function HomePage() {
  const token = await getSessionToken();
  const user = token ? await getCurrentUser(token) : null;
  if (!user) {
    // нет cookie или токен истёк/недействителен
    redirect(routes.login);
  }

  return (
    <main className="relative isolate flex min-h-dvh items-center justify-center p-4">
      <WarmBackdrop />
      <Card className="relative w-full max-w-md overflow-hidden border-border/70 bg-card/90 shadow-xl shadow-brand-red/10 backdrop-blur-sm">
        <div aria-hidden className="absolute inset-x-0 top-0 h-1.5 bg-gradient-to-r from-brand-orange via-brand-coral to-brand-red" />
        <CardContent className="flex flex-col items-center gap-4 py-6 text-center">
          <BrandMark />
          <h1 className="text-3xl font-extrabold tracking-tight text-accent-foreground">Привет, {user.name}!</h1>
          <p className="rounded-full bg-secondary px-4 py-1 text-sm font-medium text-secondary-foreground">
            {user.email}
          </p>
          <p className="text-muted-foreground">Доходы и расходы — на странице транзакций.</p>
          <Button asChild className="font-bold shadow-md shadow-brand-red/25">
            <Link href={routes.transactions}>
              Транзакции
              <ArrowRight />
            </Link>
          </Button>
          <LogoutButton />
        </CardContent>
      </Card>
    </main>
  );
}
