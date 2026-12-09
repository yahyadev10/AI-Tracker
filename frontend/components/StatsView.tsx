"use client";

import { useMemo, useState } from "react";
import { Bar, BarChart, CartesianGrid, Cell, ResponsiveContainer, Tooltip, XAxis, YAxis } from "recharts";
import { BarChart3, CheckCircle2, Clock3, History, ListChecks, Search, TrendingUp } from "lucide-react";
import { EmptyState, StatCard } from "./UI";
import { formatDate, formatDuration, getPeriodRange } from "@/lib/date";
import { activitiesForPeriod, buildTimeline, groupSummaries, summarize } from "@/lib/stats";
import type { Activity, Group, PeriodKey } from "@/lib/types";

const periods: { value: PeriodKey; label: string }[] = [
  { value: "7d", label: "7 jours" },
  { value: "30d", label: "30 jours" },
  { value: "12m", label: "12 mois" },
];

export default function StatsView({ activities, groups }: { activities: Activity[]; groups: Group[] }) {
  const [period, setPeriod] = useState<PeriodKey>("30d");
  const [search, setSearch] = useState("");
  const [groupId, setGroupId] = useState("all");
  const periodActivities = useMemo(() => activitiesForPeriod(activities, period), [activities, period]);
  const stats = summarize(periodActivities);
  const timeline = buildTimeline(periodActivities, period);
  const categoryStats = groupSummaries(periodActivities);
  const range = getPeriodRange(period);
  const history = periodActivities
    .filter((activity) => groupId === "all" || activity.groupId === Number(groupId))
    .filter((activity) => `${activity.name} ${activity.note ?? ""}`.toLowerCase().includes(search.toLowerCase()))
    .sort((a, b) => b.date.localeCompare(a.date) || (b.createdAt ?? "").localeCompare(a.createdAt ?? ""));

  return (
    <div className="space-y-6">
      <section className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Statistiques</h1>
          <p className="mt-1 text-sm text-slate-500">Du {formatDate(range.start, { day: "numeric", month: "long", year: "numeric" })} au {formatDate(range.end, { day: "numeric", month: "long", year: "numeric" })}</p>
        </div>
        <div className="flex w-fit rounded-xl border border-slate-200 bg-white p-1 shadow-sm">
          {periods.map((item) => (
            <button key={item.value} onClick={() => setPeriod(item.value)} className={`rounded-lg px-3 py-2 text-sm font-medium transition ${period === item.value ? "bg-indigo-600 text-white" : "text-slate-600 hover:bg-slate-50"}`}>{item.label}</button>
          ))}
        </div>
      </section>

      <section className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
        <StatCard title="Temps total" value={formatDuration(stats.totalMinutes)} icon={Clock3} />
        <StatCard title="Activités" value={stats.count} detail={range.label} icon={ListChecks} tone="blue" />
        <StatCard title="Temps positif" value={formatDuration(stats.positiveMinutes)} detail={`${formatDuration(stats.negativeMinutes)} négatives`} icon={CheckCircle2} tone="green" />
        <StatCard title="Part positive" value={`${stats.positiveRatio} %`} detail="calculée sur les durées" icon={TrendingUp} tone="amber" />
      </section>

      {periodActivities.length === 0 ? (
        <section className="card"><EmptyState icon={BarChart3} title="Pas encore de données" description="Ajoutez des activités sur cette période pour voir vos graphiques et votre historique." /></section>
      ) : (
        <>
          <div className="grid gap-6 xl:grid-cols-2">
            <section className="card p-5 sm:p-6">
              <h2 className="font-semibold text-slate-900">Évolution du temps</h2>
              <p className="mt-1 text-sm text-slate-500">Durée enregistrée par {period === "12m" ? "mois" : "jour"}</p>
              <div className="mt-6 h-72 w-full">
                <ResponsiveContainer width="100%" height="100%">
                  <BarChart data={timeline} margin={{ top: 5, right: 5, left: -15, bottom: 0 }}>
                    <CartesianGrid strokeDasharray="3 3" vertical={false} stroke="#e2e8f0" />
                    <XAxis dataKey="label" tickLine={false} axisLine={false} tick={{ fill: "#64748b", fontSize: 11 }} interval={period === "30d" ? 4 : 0} />
                    <YAxis tickLine={false} axisLine={false} tick={{ fill: "#64748b", fontSize: 11 }} tickFormatter={(value) => `${Math.round(Number(value) / 60)} h`} />
                    <Tooltip cursor={{ fill: "#f1f5f9" }} formatter={(value) => [formatDuration(Number(value)), "Durée"]} contentStyle={{ borderRadius: 12, border: "1px solid #e2e8f0" }} />
                    <Bar dataKey="minutes" fill="#6366f1" radius={[6, 6, 0, 0]} maxBarSize={38} />
                  </BarChart>
                </ResponsiveContainer>
              </div>
            </section>

            <section className="card p-5 sm:p-6">
              <h2 className="font-semibold text-slate-900">Répartition par catégorie</h2>
              <p className="mt-1 text-sm text-slate-500">Temps total pour chaque catégorie utilisée</p>
              <div className="mt-6 h-72 w-full">
                <ResponsiveContainer width="100%" height="100%">
                  <BarChart data={categoryStats} layout="vertical" margin={{ top: 5, right: 15, left: 5, bottom: 0 }}>
                    <CartesianGrid strokeDasharray="3 3" horizontal={false} stroke="#e2e8f0" />
                    <XAxis type="number" hide />
                    <YAxis type="category" dataKey="name" width={85} tickLine={false} axisLine={false} tick={{ fill: "#475569", fontSize: 12 }} />
                    <Tooltip cursor={{ fill: "#f1f5f9" }} formatter={(value) => [formatDuration(Number(value)), "Durée"]} contentStyle={{ borderRadius: 12, border: "1px solid #e2e8f0" }} />
                    <Bar dataKey="minutes" radius={[0, 6, 6, 0]} maxBarSize={26}>
                      {categoryStats.map((entry) => <Cell key={entry.name} fill={entry.color} />)}
                    </Bar>
                  </BarChart>
                </ResponsiveContainer>
              </div>
            </section>
          </div>

          <section className="card overflow-hidden">
            <div className="border-b border-slate-100 p-5">
              <div className="flex flex-col gap-4 lg:flex-row lg:items-center lg:justify-between">
                <div className="flex items-center gap-2"><History size={19} className="text-indigo-600" /><h2 className="font-semibold text-slate-900">Historique</h2><span className="text-sm text-slate-400">({history.length})</span></div>
                <div className="flex flex-col gap-2 sm:flex-row">
                  <label className="relative">
                    <Search className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400" size={16} />
                    <input className="input pl-9 sm:w-56" value={search} onChange={(event) => setSearch(event.target.value)} placeholder="Rechercher…" aria-label="Rechercher dans l’historique" />
                  </label>
                  <select className="input sm:w-48" value={groupId} onChange={(event) => setGroupId(event.target.value)} aria-label="Filtrer par catégorie">
                    <option value="all">Toutes les catégories</option>
                    {groups.map((group) => <option key={group.id} value={group.id}>{group.name}</option>)}
                  </select>
                </div>
              </div>
            </div>
            {history.length === 0 ? <EmptyState icon={Search} title="Aucun résultat" description="Modifiez votre recherche ou le filtre de catégorie." /> : (
              <ul className="divide-y divide-slate-100">
                {history.map((activity) => (
                  <li key={activity.id} className="flex flex-col gap-2 px-5 py-4 sm:flex-row sm:items-center sm:justify-between">
                    <div className="min-w-0">
                      <div className="flex flex-wrap items-center gap-2">
                        <span className="h-2.5 w-2.5 rounded-full" style={{ backgroundColor: activity.groupColor }} />
                        <p className="break-words font-medium text-slate-800">{activity.name}</p>
                        <span className={`text-xs ${activity.isPositive ? "text-emerald-600" : "text-rose-600"}`}>{activity.isPositive ? "Positive" : "Négative"}</span>
                      </div>
                      <p className="mt-1 text-xs text-slate-500">{formatDate(activity.date, { day: "numeric", month: "short", year: "numeric" })} · {activity.groupName}</p>
                    </div>
                    <p className="shrink-0 text-sm font-semibold text-slate-700">{formatDuration(activity.duration)}</p>
                  </li>
                ))}
              </ul>
            )}
          </section>
        </>
      )}
    </div>
  );
}
