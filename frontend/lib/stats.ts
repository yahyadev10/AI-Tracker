import { addDays, fromISODate, getPeriodRange, toISODate } from "./date";
import type { Activity, PeriodKey } from "./types";

export function activitiesForPeriod(activities: Activity[], period: PeriodKey) {
  const { start, end } = getPeriodRange(period);
  return activities.filter((activity) => activity.date >= start && activity.date <= end);
}

export function summarize(activities: Activity[]) {
  const totalMinutes = activities.reduce((sum, activity) => sum + activity.duration, 0);
  const positiveMinutes = activities
    .filter((activity) => activity.isPositive)
    .reduce((sum, activity) => sum + activity.duration, 0);

  return {
    totalMinutes,
    positiveMinutes,
    negativeMinutes: totalMinutes - positiveMinutes,
    count: activities.length,
    positiveRatio: totalMinutes ? Math.round((positiveMinutes / totalMinutes) * 100) : 0,
  };
}

export function buildTimeline(activities: Activity[], period: PeriodKey) {
  const { start } = getPeriodRange(period);

  if (period === "12m") {
    const current = fromISODate(start);
    current.setDate(1);
    return Array.from({ length: 12 }, (_, index) => {
      const month = new Date(current.getFullYear(), current.getMonth() + index, 1);
      const key = `${month.getFullYear()}-${String(month.getMonth() + 1).padStart(2, "0")}`;
      const items = activities.filter((activity) => activity.date.startsWith(key));
      return {
        label: new Intl.DateTimeFormat("fr-FR", { month: "short" }).format(month).replace(".", ""),
        minutes: items.reduce((sum, activity) => sum + activity.duration, 0),
        count: items.length,
      };
    });
  }

  const days = period === "7d" ? 7 : 30;
  return Array.from({ length: days }, (_, index) => {
    const date = addDays(start, index);
    const items = activities.filter((activity) => activity.date === date);
    return {
      label: new Intl.DateTimeFormat("fr-FR", period === "7d"
        ? { weekday: "short", day: "numeric" }
        : { day: "2-digit", month: "2-digit" }).format(fromISODate(date)).replace(".", ""),
      minutes: items.reduce((sum, activity) => sum + activity.duration, 0),
      count: items.length,
      date: toISODate(fromISODate(date)),
    };
  });
}

export function groupSummaries(activities: Activity[]) {
  const groups = new Map<string, { name: string; color: string; minutes: number; count: number; positiveMinutes: number }>();
  for (const activity of activities) {
    const current = groups.get(activity.groupName) ?? {
      name: activity.groupName,
      color: activity.groupColor,
      minutes: 0,
      count: 0,
      positiveMinutes: 0,
    };
    current.minutes += activity.duration;
    current.count += 1;
    if (activity.isPositive) current.positiveMinutes += activity.duration;
    groups.set(activity.groupName, current);
  }
  return [...groups.values()].sort((a, b) => b.minutes - a.minutes);
}
