import { cn } from "@/shared/lib/utils";

/** Фон: белый с мягкими красно-оранжевыми пятнами по краям. Кладётся внутрь relative-контейнера. */
export function WarmBackdrop({ className }: { className?: string }) {
  return (
    <div aria-hidden className={cn("pointer-events-none absolute inset-0 -z-10 overflow-hidden bg-background", className)}>
      <div className="absolute -top-32 -left-24 size-96 rounded-full bg-brand-orange/20 blur-3xl" />
      <div className="absolute top-1/3 -right-32 size-[28rem] rounded-full bg-brand-red/15 blur-3xl" />
      <div className="absolute -bottom-40 left-1/4 size-96 rounded-full bg-brand-coral/15 blur-3xl" />
    </div>
  );
}
