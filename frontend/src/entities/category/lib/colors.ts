/** Палитра цветов категорий (`#RRGGBB`, как требует бекенд). */
export const CATEGORY_COLORS = [
  "#E5484D",
  "#F76B15",
  "#FFB224",
  "#46A758",
  "#12A594",
  "#0091FF",
  "#3E63DD",
  "#8E4EC6",
  "#D6409F",
  "#AD7F58",
  "#6F6E77",
  "#1C2024",
] as const;

export type CategoryColor = (typeof CATEGORY_COLORS)[number];

/** Названия цветов палитры — для подписей и скринридеров. */
export const CATEGORY_COLOR_LABELS: Record<CategoryColor, string> = {
  "#E5484D": "Красный",
  "#F76B15": "Оранжевый",
  "#FFB224": "Жёлтый",
  "#46A758": "Зелёный",
  "#12A594": "Бирюзовый",
  "#0091FF": "Голубой",
  "#3E63DD": "Синий",
  "#8E4EC6": "Фиолетовый",
  "#D6409F": "Розовый",
  "#AD7F58": "Коричневый",
  "#6F6E77": "Серый",
  "#1C2024": "Чёрный",
};
