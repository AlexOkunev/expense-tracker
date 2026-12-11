import { cn } from "@/shared/lib/utils";

const graphemes = new Intl.Segmenter("ru", { granularity: "grapheme" });

/** Первый символ слова целиком (эмодзи и составные символы не разрезаются по суррогатным парам). */
function firstGrapheme(word: string): string {
  return graphemes.segment(word)[Symbol.iterator]().next().value?.segment ?? "";
}

/** Инициалы из имени: «Анна Петрова» → «АП», «alex» → «A». */
function initials(name: string): string {
  const letters = name
    .trim()
    .split(/\s+/)
    .slice(0, 2)
    .map((word) => firstGrapheme(word).toUpperCase());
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
