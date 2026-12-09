import Link from "next/link";
import { RegisterForm } from "@/features/auth/register";
import { REDIRECT_PARAM, routes } from "@/shared/config";
import { BrandMark } from "@/shared/ui/brand-mark";
import { Card, CardContent, CardDescription, CardFooter, CardHeader, CardTitle } from "@/shared/ui/card";

type Props = { searchParams: Promise<Record<string, string | string[] | undefined>> };

export async function RegisterPage({ searchParams }: Props) {
  const from = (await searchParams)[REDIRECT_PARAM];
  const redirectTo = typeof from === "string" ? from : undefined;
  const loginHref = redirectTo
    ? `${routes.login}?${new URLSearchParams({ [REDIRECT_PARAM]: redirectTo })}`
    : routes.login;

  return (
    <Card className="relative w-full max-w-sm overflow-hidden border-border/70 bg-card/90 shadow-xl shadow-brand-red/10 backdrop-blur-sm">
      <div aria-hidden className="absolute inset-x-0 top-0 h-1.5 bg-gradient-to-r from-brand-red to-brand-orange" />
      <CardHeader className="items-center text-center">
        <BrandMark className="mx-auto mb-2" />
        <CardTitle className="text-2xl font-extrabold text-accent-foreground">Регистрация</CardTitle>
        <CardDescription>Создайте аккаунт, чтобы вести учёт расходов</CardDescription>
      </CardHeader>
      <CardContent>
        <RegisterForm redirectTo={redirectTo} />
      </CardContent>
      <CardFooter className="justify-center text-sm text-muted-foreground">
        Уже есть аккаунт?&nbsp;
        <Link href={loginHref} className="font-semibold text-primary underline-offset-4 hover:underline">
          Войти
        </Link>
      </CardFooter>
    </Card>
  );
}
