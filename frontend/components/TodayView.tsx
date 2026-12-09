"use client";

import { useState } from "react";
import { CalendarDays, CheckCircle2, ChevronLeft, ChevronRight, Clock3, ListChecks, Pencil, StickyNote, Trash2, TrendingUp } from "lucide-react";
import ActivityForm from "./ActivityForm";
import { EmptyState, StatCard } from "./UI";
import { addDays, formatDate, formatDuration, toISODate } from "@/lib/date";
import { summarize } from "@/lib/stats";
import type { Activity, ActivityInput, Group } from "@/lib/types";

const priorityLabels = ["Faible", "Normale", "Élevée"];

export default function TodayView({ activities, groups, selectedDate, onDateChange, onCreate, onUpdate, onDelete, onOpenCategories }: {
  activities: Activity[];
  groups: Group[];
  selectedDate: string;
  onDateChange: (date: string) => void;
  onCreate: (input: ActivityInput) => Promise<void>;
  onUpdate: (id: number, input: ActivityInput) => Promise<void>;
  onDelete: (id: number) => Promise<void>;
  onOpenCategories: () => void;
}) {
  const [editing, setEditing] = useState<Activity | null>(null);
  const dayActivities = activities
    .filter((activity) => activity.date === selectedDate)
    .sort((a, b) => (b.createdAt ?? "").localeCompare(a.createdAt ?? ""));
  const stats = summarize(dayActivities);

  async function handleSubmit(input: ActivityInput) {
    if (editing) {
      await onUpdate(editing.id, input);
      setEditing(null);
    } else {
      await onCreate(input);
    }
    onDateChange(input.date);
  }

  return (
    <div className="space-y-6">
      <section className="card flex flex-col gap-4 p-4 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <p className="text-sm font-medium text-indigo-600">Journal d’activités</p>
          <h1 className="mt-1 text-xl font-bold capitalize text-slate-900">{formatDate(selectedDate)}</h1>
        </div>
        <div className="flex items-center gap-2">
          <button className="icon-button border border-slate-200" onClick={() => onDateChange(addDays(selectedDate, -1))} aria-label="Jour précédent"><ChevronLeft size={19} /></button>
          <input aria-label="Choisir une date" type="date" className="input w-auto" max={toISODate()} value={selectedDate} onChange={(event) => { if (event.target.value) onDateChange(event.target.value); }} />
          <button className="icon-button border border-slate-200" disabled={selectedDate >= toISODate()} onClick={() => onDateChange(addDays(selectedDate, 1))} aria-label="Jour suivant"><ChevronRight size={19} /></button>
          {selectedDate !== toISODate() && <button className="btn-secondary px-3" onClick={() => onDateChange(toISODate())}>Aujourd’hui</button>}
        </div>
      </section>

      <section className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
        <StatCard title="Temps enregistré" value={formatDuration(stats.totalMinutes)} icon={Clock3} />
        <StatCard title="Activités" value={stats.count} detail="sur la date choisie" icon={ListChecks} tone="blue" />
        <StatCard title="Temps positif" value={formatDuration(stats.positiveMinutes)} icon={CheckCircle2} tone="green" />
        <StatCard title="Part positive" value={`${stats.positiveRatio} %`} detail={`${formatDuration(stats.negativeMinutes)} négatives`} icon={TrendingUp} tone="amber" />
      </section>

      <div className="grid items-start gap-6 xl:grid-cols-[minmax(0,1.05fr)_minmax(0,0.95fr)]">
        <ActivityForm key={editing?.id ?? "new"} groups={groups} selectedDate={selectedDate} activity={editing} onSubmit={handleSubmit} onCancel={() => setEditing(null)} onOpenCategories={onOpenCategories} />

        <section className="card overflow-hidden">
          <div className="flex items-center justify-between border-b border-slate-100 px-5 py-4">
            <div>
              <h2 className="font-semibold text-slate-900">Activités du jour</h2>
              <p className="mt-0.5 text-xs text-slate-500">{dayActivities.length} élément{dayActivities.length > 1 ? "s" : ""}</p>
            </div>
            <CalendarDays className="text-slate-400" size={20} />
          </div>
          {dayActivities.length === 0 ? (
            <EmptyState icon={ListChecks} title="Aucune activité" description="Utilisez le formulaire pour commencer votre suivi sur cette date." />
          ) : (
            <ul className="divide-y divide-slate-100">
              {dayActivities.map((activity) => (
                <li key={activity.id} className="p-5 transition hover:bg-slate-50/70">
                  <div className="flex items-start justify-between gap-3">
                    <div className="min-w-0">
                      <div className="flex flex-wrap items-center gap-2">
                        <span className="rounded-full px-2.5 py-1 text-xs font-medium" style={{ backgroundColor: `${activity.groupColor}18`, color: activity.groupColor }}>{activity.groupName}</span>
                        <span className={`text-xs font-medium ${activity.isPositive ? "text-emerald-600" : "text-rose-600"}`}>{activity.isPositive ? "Positive" : "Négative"}</span>
                      </div>
                      <h3 className="mt-2 break-words font-semibold text-slate-900">{activity.name}</h3>
                      <p className="mt-1 text-sm text-slate-500">{formatDuration(activity.duration)} · Importance {priorityLabels[activity.priority] ?? "Normale"}</p>
                      {activity.note && <p className="mt-3 flex items-start gap-2 rounded-lg bg-slate-50 p-3 text-sm text-slate-600"><StickyNote className="mt-0.5 shrink-0 text-slate-400" size={15} />{activity.note}</p>}
                    </div>
                    <div className="flex shrink-0">
                      <button className="icon-button" onClick={() => setEditing(activity)} aria-label={`Modifier ${activity.name}`}><Pencil size={17} /></button>
                      <button className="icon-button hover:bg-rose-50 hover:text-rose-600" onClick={() => { if (window.confirm("Supprimer cette activité ?")) void onDelete(activity.id); }} aria-label={`Supprimer ${activity.name}`}><Trash2 size={17} /></button>
                    </div>
                  </div>
                </li>
              ))}
            </ul>
          )}
        </section>
      </div>
    </div>
  );
}
