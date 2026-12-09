import type { PeriodKey } from "./types";

export function toISODate(date = new Date()): string {
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, "0");
  const day = String(date.getDate()).padStart(2, "0");
  return `${year}-${month}-${day}`;
}

export function fromISODate(value: string): Date {
  const [year, month, day] = value.split("-").map(Number);
  return new Date(year, month - 1, day);
}

export function addDays(value: string, amount: number): string {
  const date = fromISODate(value);
  date.setDate(date.getDate() + amount);
  return toISODate(date);
}

export function formatDate(value: string, options?: Intl.DateTimeFormatOptions): string {
  return new Intl.DateTimeFormat("fr-FR", options ?? {
    weekday: "long",
    day: "numeric",
    month: "long",
    year: "numeric",
  }).format(fromISODate(value));
}

export function formatDuration(minutes: number): string {
  const rounded = Math.round(minutes);
  if (rounded < 60) return `${rounded} min`;
  const hours = Math.floor(rounded / 60);
  const rest = rounded % 60;
  return rest ? `${hours} h ${String(rest).padStart(2, "0")}` : `${hours} h`;
}

export function getPeriodRange(period: PeriodKey) {
  const end = toISODate();
  let start: string;
  if (period === "12m") {
    const today = fromISODate(end);
    start = toISODate(new Date(today.getFullYear(), today.getMonth() - 11, 1));
  } else {
    start = addDays(end, period === "7d" ? -6 : -29);
  }
  const labels: Record<PeriodKey, string> = {
    "7d": "7 derniers jours",
    "30d": "30 derniers jours",
    "12m": "12 derniers mois",
  };
  return { start, end, label: labels[period] };
}
