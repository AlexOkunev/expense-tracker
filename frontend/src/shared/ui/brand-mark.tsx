import { Wallet } from "lucide-react";
import { cn } from "@/shared/lib/utils";

/** Логотип: кошелёк в красно-оранжевом градиенте. */
export function BrandMark({ className }: { className?: string }) {
  return (
    <div
      className={cn(
        "flex size-12 items-center justify-center rounded-xl bg-gradient-to-br from-brand-orange to-brand-red text-primary-foreground shadow-md shadow-brand-red/25",
        className,
      )}
    >
      <Wallet className="size-6" strokeWidth={2.2} />
    </div>
  );
}
