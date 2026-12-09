import Link from "next/link";
import { LoginForm } from "@/features/auth/login";
import { REDIRECT_PARAM, routes } from "@/shared/config";
import { BrandMark } from "@/shared/ui/brand-mark";
import { Card, CardContent, CardDescription, CardFooter, CardHeader, CardTitle } from "@/shared/ui/card";

type Props = { searchParams: Promise<Record<string, string | string[] | undefined>> };

export async function LoginPage({ searchParams }: Props) {
  const from = (await searchParams)[REDIRECT_PARAM];
  const redirectTo = typeof from === "string" ? from : undefined;
  const registerHref = redirectTo
    ? `${routes.register}?${new URLSearchParams({ [REDIRECT_PARAM]: redirectTo })}`
    : routes.register;

  return (
    <Card className="relative w-full max-w-sm overflow-hidden border-border/70 bg-card/90 shadow-xl shadow-brand-red/10 backdrop-blur-sm">
      <div aria-hidden className="absolute inset-x-0 top-0 h-1.5 bg-gradient-to-r from-brand-orange to-brand-red" />
      <CardHeader className="items-center text-center">
        <BrandMark className="mx-auto mb-2" />
        <CardTitle className="text-2xl font-extrabold text-accent-foreground">Вход</CardTitle>
        <CardDescription>С возвращением! Введите email и пароль</CardDescription>
      </CardHeader>
      <CardContent>
        <LoginForm redirectTo={redirectTo} />
      </CardContent>
      <CardFooter className="justify-center text-sm text-muted-foreground">
        Нет аккаунта?&nbsp;
        <Link href={registerHref} className="font-semibold text-primary underline-offset-4 hover:underline">
          Зарегистрироваться
        </Link>
      </CardFooter>
    </Card>
  );
}
