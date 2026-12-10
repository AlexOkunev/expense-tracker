import { cn } from "@/shared/lib/utils";
import { renderCategoryIcon } from "../lib/icons";

type CategoryIconProps = {
  icon: string;
  color: string;
  className?: string;
};

/** Иконка категории в круге её цвета (фон — тот же цвет с прозрачностью). */
export function CategoryIcon({ icon, color, className }: CategoryIconProps) {
  return (
    <span
      aria-hidden
      className={cn("flex size-9 shrink-0 items-center justify-center rounded-full", className)}
      style={{ backgroundColor: `${color}1f`, color }}
    >
      {renderCategoryIcon(icon, { className: "size-[55%]", strokeWidth: 2.2 })}
    </span>
  );
}
