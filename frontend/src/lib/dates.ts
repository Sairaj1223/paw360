// Dates travel as text like "2026-12-24", so they never shift between time zones.

export function today(): string {
  return new Date().toLocaleDateString("en-CA"); // en-CA writes dates as 2026-12-24
}

export function formatDate(date: string): string {
  const [year, month, day] = date.split("-").map(Number);
  return new Date(year, month - 1, day).toLocaleDateString("en-IN", {
    day: "numeric",
    month: "short",
    year: "numeric",
  });
}
