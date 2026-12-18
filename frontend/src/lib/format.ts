// Pure helpers (no React): the same functions as ui.js of v1.0, now with types.
import type { Level, Rating } from "../api/types";

/** "1 lesson", "5 lessons". */
export function plural(count: number, word: string): string {
  return `${count} ${word}${count === 1 ? "" : "s"}`;
}

export function formatPrice(price: string): string {
  return Number(price) === 0 ? "Free" : `$${price}`;
}

export function formatMinutes(minutes: number): string {
  const h = Math.floor(minutes / 60);
  const m = minutes % 60;
  return h > 0 ? `${h} h ${m} min` : `${m} min`;
}

export function formatRating(rating: Rating): string {
  return rating.average === null ? "No ratings yet" : `★ ${rating.average.toFixed(1)} (${rating.count})`;
}

export function levelLabel(level: Level): string {
  return level.charAt(0) + level.slice(1).toLowerCase();
}
