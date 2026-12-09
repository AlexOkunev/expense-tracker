import type { components } from "@/shared/api";

/** Категория пользователя. Бекенд всегда отдаёт все поля, но springdoc помечает их необязательными. */
export type Category = Required<components["schemas"]["CategoryView"]>;
