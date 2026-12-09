import { TriangleAlert } from "lucide-react";
import Link from "next/link";
import type { ReactNode } from "react";
import { routes } from "@/shared/config";
import { BrandMark } from "@/shared/ui/brand-mark";
import { Card, CardContent, CardHeader, CardTitle } from "@/shared/ui/card";

export type LegalSection = { title: string; body: ReactNode };

type Props = { title: string; sections: LegalSection[] };

/** Каркас юридического документа: заголовок, пометка «черновик», нумерованные разделы. */
export function LegalDocument({ title, sections }: Props) {
  return (
    <Card className="relative w-full max-w-2xl overflow-hidden border-border/70 bg-card/90 shadow-xl shadow-brand-red/10 backdrop-blur-sm">
      <div aria-hidden className="absolute inset-x-0 top-0 h-1.5 bg-gradient-to-r from-brand-orange to-brand-red" />
      <CardHeader className="items-center text-center">
        <BrandMark className="mx-auto mb-2" />
        <CardTitle className="text-2xl font-extrabold text-accent-foreground">{title}</CardTitle>
      </CardHeader>
      <CardContent className="flex flex-col gap-6">
        {/* TODO: заменить заглушку на утверждённый юридический текст */}
        <p className="flex items-start gap-2 rounded-lg bg-secondary px-4 py-3 text-sm text-secondary-foreground">
          <TriangleAlert className="mt-0.5 size-4 shrink-0" />
          Черновик: окончательный текст документа будет опубликован позже.
        </p>
        {sections.map((section, i) => (
          <section key={section.title} className="flex flex-col gap-2">
            <h2 className="text-lg font-bold">
              {i + 1}. {section.title}
            </h2>
            <div className="leading-relaxed text-muted-foreground">{section.body}</div>
          </section>
        ))}
        <Link href={routes.register} className="self-center text-sm font-semibold text-primary hover:underline">
          ← Вернуться к регистрации
        </Link>
      </CardContent>
    </Card>
  );
}
