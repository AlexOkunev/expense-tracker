import {
  Baby,
  Banknote,
  BookOpen,
  Briefcase,
  Bus,
  Car,
  Coffee,
  CreditCard,
  Dumbbell,
  Film,
  Fuel,
  Gamepad2,
  Gift,
  GraduationCap,
  HeartPulse,
  House,
  type LucideIcon,
  type LucideProps,
  PawPrint,
  PiggyBank,
  Pill,
  Plane,
  Receipt,
  Shirt,
  ShoppingBag,
  ShoppingCart,
  Smartphone,
  Tag,
  TrendingUp,
  Utensils,
  Wallet,
  Wifi,
  Zap,
} from "lucide-react";
import { createElement, type ReactElement } from "react";

/**
 * Иконки, из которых пользователь выбирает иконку категории. Ключ — идентификатор lucide в kebab-case:
 * его хранит бекенд (`CategoryRequest.icon`). Явный список, а не динамический импорт, — чтобы в бандл
 * попали только эти иконки.
 */
export const CATEGORY_ICONS = {
  "shopping-cart": ShoppingCart,
  utensils: Utensils,
  coffee: Coffee,
  house: House,
  zap: Zap,
  wifi: Wifi,
  smartphone: Smartphone,
  car: Car,
  fuel: Fuel,
  bus: Bus,
  plane: Plane,
  "heart-pulse": HeartPulse,
  pill: Pill,
  dumbbell: Dumbbell,
  shirt: Shirt,
  "shopping-bag": ShoppingBag,
  gift: Gift,
  film: Film,
  "gamepad-2": Gamepad2,
  "book-open": BookOpen,
  "graduation-cap": GraduationCap,
  baby: Baby,
  "paw-print": PawPrint,
  receipt: Receipt,
  "credit-card": CreditCard,
  briefcase: Briefcase,
  banknote: Banknote,
  wallet: Wallet,
  "piggy-bank": PiggyBank,
  "trending-up": TrendingUp,
  tag: Tag,
} satisfies Record<string, LucideIcon>;

export type CategoryIconId = keyof typeof CATEGORY_ICONS;

/** Названия иконок — для подписей и скринридеров. */
export const CATEGORY_ICON_LABELS: Record<CategoryIconId, string> = {
  "shopping-cart": "Продукты",
  utensils: "Рестораны",
  coffee: "Кофе",
  house: "Дом",
  zap: "Электричество",
  wifi: "Интернет",
  smartphone: "Телефон",
  car: "Автомобиль",
  fuel: "Топливо",
  bus: "Транспорт",
  plane: "Путешествия",
  "heart-pulse": "Здоровье",
  pill: "Лекарства",
  dumbbell: "Спорт",
  shirt: "Одежда",
  "shopping-bag": "Покупки",
  gift: "Подарки",
  film: "Кино",
  "gamepad-2": "Игры",
  "book-open": "Книги",
  "graduation-cap": "Образование",
  baby: "Дети",
  "paw-print": "Питомцы",
  receipt: "Счета",
  "credit-card": "Карта",
  briefcase: "Работа",
  banknote: "Наличные",
  wallet: "Кошелёк",
  "piggy-bank": "Накопления",
  "trending-up": "Инвестиции",
  tag: "Прочее",
};

/**
 * Элемент иконки по идентификатору; неизвестная (например, заданная через API) — метка.
 * Возвращает элемент, а не компонент: компонент, выбранный во время рендера, ломает React Compiler.
 */
export function renderCategoryIcon(id: string, props: LucideProps): ReactElement {
  return createElement((CATEGORY_ICONS as Record<string, LucideIcon>)[id] ?? Tag, props);
}
