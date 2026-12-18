import type { Level } from "../api/types";
import { levelLabel } from "../lib/format";

export function LevelBadge({ level }: { level: Level }) {
  const css = level === "BEGINNER" ? "badge" : "badge badge-intermediate";
  return <span className={css}>{levelLabel(level)}</span>;
}
