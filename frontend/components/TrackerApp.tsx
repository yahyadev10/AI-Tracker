"use client";

import { useCallback, useEffect, useState } from "react";
import { BarChart3, BrainCircuit, CalendarCheck2, CheckCircle2, FolderOpen, RefreshCw, XCircle } from "lucide-react";
import TodayView from "./TodayView";
import StatsView from "./StatsView";
import CategoriesView from "./CategoriesView";
import AIView from "./AIView";
import { LoadingScreen } from "./UI";
import { api } from "@/lib/api";
import { toISODate } from "@/lib/date";
import type { Activity, ActivityInput, Group, GroupInput } from "@/lib/types";

type Tab = "today" | "stats" | "categories" | "ai";
type Notification = { type: "success" | "error"; text: string } | null;

const tabs = [
  { id: "today" as const, label: "Journal", icon: CalendarCheck2 },
  { id: "stats" as const, label: "Statistiques", icon: BarChart3 },
  { id: "categories" as const, label: "Catégories", icon: FolderOpen },
  { id: "ai" as const, label: "Analyse IA", icon: BrainCircuit },
];

export default function TrackerApp() {
  const [tab, setTab] = useState<Tab>("today");
  const [groups, setGroups] = useState<Group[]>([]);
  const [activities, setActivities] = useState<Activity[]>([]);
  const [selectedDate, setSelectedDate] = useState(toISODate());
  const [loading, setLoading] = useState(true);
  const [refreshing, setRefreshing] = useState(false);
  const [loadError, setLoadError] = useState("");
  const [notification, setNotification] = useState<Notification>(null);

  const loadData = useCallback(async (initial = false) => {
    if (initial) setLoading(true);
    else setRefreshing(true);
    setLoadError("");
    try {
      const [nextGroups, nextActivities] = await Promise.all([api.listGroups(), api.listActivities()]);
      setGroups(nextGroups.sort((a, b) => a.name.localeCompare(b.name)));
      setActivities(nextActivities);
    } catch (error) {
      setLoadError(error instanceof Error ? error.message : "Impossible de charger les données.");
    } finally {
      setLoading(false);
      setRefreshing(false);
    }
  }, []);

  useEffect(() => { void loadData(true); }, [loadData]);
  useEffect(() => {
    if (!notification) return;
    const timeout = window.setTimeout(() => setNotification(null), 4000);
    return () => window.clearTimeout(timeout);
  }, [notification]);

  async function createActivity(input: ActivityInput) {
    const created = await api.createActivity(input);
    setActivities((current) => [created, ...current]);
    setNotification({ type: "success", text: "Activité ajoutée." });
  }

  async function updateActivity(id: number, input: ActivityInput) {
    const updated = await api.updateActivity(id, input);
    setActivities((current) => current.map((activity) => activity.id === id ? updated : activity));
    setNotification({ type: "success", text: "Activité modifiée." });
  }

  async function deleteActivity(id: number) {
    try {
      await api.deleteActivity(id);
      setActivities((current) => current.filter((activity) => activity.id !== id));
      setNotification({ type: "success", text: "Activité supprimée." });
    } catch (error) {
      setNotification({ type: "error", text: error instanceof Error ? error.message : "Suppression impossible." });
    }
  }

  async function createGroup(input: GroupInput) {
    const created = await api.createGroup(input);
    setGroups((current) => [...current, created].sort((a, b) => a.name.localeCompare(b.name)));
    setNotification({ type: "success", text: "Catégorie ajoutée." });
  }

  async function updateGroup(id: number, input: GroupInput) {
    const updated = await api.updateGroup(id, input);
    setGroups((current) => current.map((group) => group.id === id ? updated : group).sort((a, b) => a.name.localeCompare(b.name)));
    setActivities((current) => current.map((activity) => activity.groupId === id ? { ...activity, groupName: updated.name, groupColor: updated.color } : activity));
    setNotification({ type: "success", text: "Catégorie modifiée." });
  }

  async function deleteGroup(id: number) {
    await api.deleteGroup(id);
    setGroups((current) => current.filter((group) => group.id !== id));
    setNotification({ type: "success", text: "Catégorie supprimée." });
  }

  if (loading) return <LoadingScreen />;

  return (
    <div className="min-h-screen">
      <header className="sticky top-0 z-30 border-b border-slate-200/80 bg-white/95 backdrop-blur">
        <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8">
          <div className="flex h-16 items-center justify-between gap-4">
            <button onClick={() => setTab("today")} className="flex items-center gap-3 text-left">
              <span className="flex h-10 w-10 items-center justify-center rounded-xl bg-indigo-600 text-white shadow-sm"><BarChart3 size={22} /></span>
              <span>
                <span className="block text-lg font-bold tracking-tight text-slate-900">AI Tracker</span>
                <span className="hidden text-xs text-slate-500 sm:block">Votre temps, simplement.</span>
              </span>
            </button>
            <button className="btn-secondary px-3" onClick={() => void loadData()} disabled={refreshing} title="Actualiser les données">
              <RefreshCw size={17} className={refreshing ? "animate-spin" : ""} /><span className="hidden sm:inline">Actualiser</span>
            </button>
          </div>
          <nav className="flex gap-1 overflow-x-auto pb-2" aria-label="Navigation principale">
            {tabs.map(({ id, label, icon: Icon }) => (
              <button key={id} onClick={() => setTab(id)} className={`flex shrink-0 items-center gap-2 rounded-xl px-4 py-2.5 text-sm font-medium transition ${tab === id ? "bg-indigo-50 text-indigo-700" : "text-slate-500 hover:bg-slate-50 hover:text-slate-800"}`} aria-current={tab === id ? "page" : undefined}>
                <Icon size={17} />{label}
              </button>
            ))}
          </nav>
        </div>
      </header>

      <main className="mx-auto max-w-7xl px-4 py-6 sm:px-6 sm:py-8 lg:px-8">
        {loadError && (
          <div role="alert" className="mb-6 flex flex-col gap-3 rounded-2xl border border-rose-200 bg-rose-50 p-4 text-sm text-rose-700 sm:flex-row sm:items-center sm:justify-between">
            <span>{loadError} Vérifiez que le backend et PostgreSQL sont démarrés.</span>
            <button className="btn-secondary border-rose-200 bg-white text-rose-700" onClick={() => void loadData()}>Réessayer</button>
          </div>
        )}

        {tab === "today" && <TodayView activities={activities} groups={groups} selectedDate={selectedDate} onDateChange={setSelectedDate} onCreate={createActivity} onUpdate={updateActivity} onDelete={deleteActivity} onOpenCategories={() => setTab("categories")} />}
        {tab === "stats" && <StatsView activities={activities} groups={groups} />}
        {tab === "categories" && <CategoriesView groups={groups} activities={activities} onCreate={createGroup} onUpdate={updateGroup} onDelete={deleteGroup} />}
        {tab === "ai" && <AIView activities={activities} />}
      </main>

      <footer className="mx-auto max-w-7xl px-4 pb-8 pt-2 text-center text-xs text-slate-400 sm:px-6 lg:px-8">AI Tracker · Suivi d’activités et analyse du temps</footer>

      {notification && (
        <div role="status" className={`fixed bottom-5 left-1/2 z-50 flex w-[calc(100%-2rem)] max-w-md -translate-x-1/2 items-center gap-3 rounded-xl px-4 py-3 text-sm font-medium text-white shadow-lg ${notification.type === "success" ? "bg-emerald-600" : "bg-rose-600"}`}>
          {notification.type === "success" ? <CheckCircle2 size={19} /> : <XCircle size={19} />}{notification.text}
        </div>
      )}
    </div>
  );
}
