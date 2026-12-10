import { cn } from "@/shared/lib/utils";

/** Инициалы из имени: «Анна Петрова» → «АП», «alex» → «A». */
function initials(name: string): string {
  const letters = name
    .trim()
    .split(/\s+/)
    .slice(0, 2)
    .map((word) => word.charAt(0).toUpperCase());
  return letters.join("") || "?";
}

/** Аватар пользователя: инициалы в фирменном градиенте. */
export function UserAvatar({ name, className }: { name: string; className?: string }) {
  return (
    <span
      aria-hidden
      className={cn(
        "flex size-10 shrink-0 items-center justify-center rounded-full bg-gradient-to-br from-brand-orange to-brand-red text-sm font-bold text-primary-foreground",
        className,
      )}
    >
      {initials(name)}
    </span>
  );
}
