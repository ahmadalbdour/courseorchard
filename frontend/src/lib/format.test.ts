import { describe, expect, it } from "vitest";
import { formatMinutes, formatPrice, formatRating, plural } from "./format";

describe("format", () => {
  it.each([
    [12, "12 min"],
    [60, "1 h 0 min"],
    [115, "1 h 55 min"],
    [288, "4 h 48 min"],
  ])("formatMinutes(%i) is %s", (minutes, text) => {
    expect(formatMinutes(minutes)).toBe(text);
  });

  it("shows Free for a zero price and dollars otherwise", () => {
    expect(formatPrice("0.00")).toBe("Free");
    expect(formatPrice("29.99")).toBe("$29.99");
  });

  it("writes the rating, or that there is none", () => {
    expect(formatRating({ average: 4.5, count: 2 })).toBe("★ 4.5 (2)");
    expect(formatRating({ average: null, count: 0 })).toBe("No ratings yet");
  });

  it("uses the singular for one", () => {
    expect(plural(1, "lesson")).toBe("1 lesson");
    expect(plural(3, "lesson")).toBe("3 lessons");
  });
});
