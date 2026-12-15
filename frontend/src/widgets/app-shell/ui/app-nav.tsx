"use client";

import { ArrowLeftRight, LayoutDashboard, type LucideIcon, Shapes } from "lucide-react";
import Link from "next/link";
import { usePathname } from "next/navigation";
import { routes } from "@/shared/config";
import { cn } from "@/shared/lib/utils";

const items: { href: string; label: string; icon: LucideIcon }[] = [
  { href: routes.home, label: "Главная", icon: LayoutDashboard },
  { href: routes.transactions, label: "Транзакции", icon: ArrowLeftRight },
  { href: routes.categories, label: "Категории", icon: Shapes },
];

function isActive(pathname: string, href: string): boolean {
  return href === routes.home ? pathname === href : pathname === href || pathname.startsWith(`${href}/`);
}

/** Разделы приложения: столбцом в боковой панели, строкой на узком экране. */
export function AppNav() {
  const pathname = usePathname();
  return (
    <nav aria-label="Разделы" className="flex gap-1 md:flex-col">
      {items.map(({ href, label, icon: Icon }) => {
        const active = isActive(pathname, href);
        return (
          <Link
            key={href}
            href={href}
            aria-current={active ? "page" : undefined}
            className={cn(
              "flex flex-1 items-center justify-center gap-2 rounded-lg px-3 py-2 text-sm font-semibold transition-colors md:flex-none md:justify-start",
              active
                ? "bg-primary text-primary-foreground shadow-sm shadow-brand-red/25"
                : "text-muted-foreground hover:bg-accent hover:text-accent-foreground",
            )}
          >
            <Icon className="size-4 shrink-0" />
            {label}
          </Link>
        );
      })}
    </nav>
  );
}
