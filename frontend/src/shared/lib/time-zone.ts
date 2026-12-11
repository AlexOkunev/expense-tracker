import "server-only";

import { cookies } from "next/headers";
import { TIME_ZONE_COOKIE } from "@/shared/config";

/** Часовой пояс пользователя из cookie (его пишет `TimeZoneSync`); `undefined`, если нет или неизвестен. */
export async function getUserTimeZone(): Promise<string | undefined> {
  const value = (await cookies()).get(TIME_ZONE_COOKIE)?.value;
  if (!value) return undefined;
  try {
    new Intl.DateTimeFormat("en", { timeZone: value });
    return value;
  } catch {
    return undefined;
  }
}
