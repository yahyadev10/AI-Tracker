"use client";

import { useState } from "react";
import { BrainCircuit, CheckCircle2, Lightbulb, ListTodo, LoaderCircle, ShieldCheck, Sparkles } from "lucide-react";
import { formatDuration, getPeriodRange } from "@/lib/date";
import { activitiesForPeriod, summarize } from "@/lib/stats";
import type { Activity, AIAnalysis, PeriodKey } from "@/lib/types";

const periods: { value: PeriodKey; label: string }[] = [
  { value: "7d", label: "7 derniers jours" },
  { value: "30d", label: "30 derniers jours" },
  { value: "12m", label: "12 derniers mois" },
];

export default function AIView({ activities }: { activities: Activity[] }) {
  const [period, setPeriod] = useState<PeriodKey>("30d");
  const [analysis, setAnalysis] = useState<AIAnalysis | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const periodActivities = activitiesForPeriod(activities, period);
  const stats = summarize(periodActivities);

  async function runAnalysis() {
    setLoading(true);
    setError("");
    setAnalysis(null);
    try {
      const response = await fetch("/api/ai-analysis", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          dateRange: getPeriodRange(period),
          activities: periodActivities.map((activity) => ({
            name: activity.name,
            duration: activity.duration,
            date: activity.date,
            isPositive: activity.isPositive,
            groupName: activity.groupName,
          })),
        }),
      });
      const body = await response.json();
      if (!response.ok) throw new Error(body.error ?? "L’analyse IA est indisponible pour le moment.");
      setAnalysis(body.analysis);
    } catch (analysisError) {
      setError(analysisError instanceof Error ? analysisError.message : "L’analyse IA est indisponible pour le moment.");
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="space-y-6">
      <section>
        <div className="flex items-center gap-3">
          <span className="rounded-xl bg-indigo-100 p-2.5 text-indigo-600"><BrainCircuit size={23} /></span>
          <div>
            <h1 className="text-2xl font-bold text-slate-900">Analyse IA</h1>
            <p className="mt-1 text-sm text-slate-500">Un regard simple et factuel sur votre utilisation du temps.</p>
          </div>
        </div>
      </section>

      <section className="card p-5 sm:p-6">
        <div className="grid gap-5 lg:grid-cols-[1fr_auto] lg:items-end">
          <div>
            <label className="label" htmlFor="ai-period">Période à analyser</label>
            <select id="ai-period" className="input max-w-md" value={period} disabled={loading} onChange={(event) => { setPeriod(event.target.value as PeriodKey); setAnalysis(null); setError(""); }}>
              {periods.map((item) => <option key={item.value} value={item.value}>{item.label}</option>)}
            </select>
            <p className="mt-3 text-sm text-slate-600"><strong>{periodActivities.length}</strong> activité{periodActivities.length > 1 ? "s" : ""} · <strong>{formatDuration(stats.totalMinutes)}</strong> enregistrées</p>
          </div>
          <button className="btn-primary min-w-48" disabled={loading || periodActivities.length === 0} onClick={() => void runAnalysis()}>
            {loading ? <LoaderCircle className="animate-spin" size={18} /> : <Sparkles size={18} />}
            {loading ? "Analyse en cours…" : "Lancer l’analyse"}
          </button>
        </div>
        <div className="mt-5 flex items-start gap-2 rounded-xl bg-slate-50 p-3 text-xs text-slate-500">
          <ShieldCheck className="mt-0.5 shrink-0 text-emerald-600" size={16} />
          <p>Seuls les noms, dates, durées, types et catégories sont analysés. Vos notes ne sont pas envoyées au service IA.</p>
        </div>
      </section>

      {periodActivities.length === 0 && (
        <section className="card p-6 text-center text-sm text-slate-500">Ajoutez au moins une activité sur cette période pour lancer une analyse.</section>
      )}
      {error && <section role="alert" className="rounded-2xl border border-rose-200 bg-rose-50 p-5 text-sm text-rose-700"><strong>Analyse indisponible.</strong><p className="mt-1">{error}</p></section>}

      {!analysis && !loading && !error && periodActivities.length > 0 && (
        <section className="card p-8 text-center sm:p-12">
          <Lightbulb className="mx-auto text-amber-500" size={32} />
          <h2 className="mt-4 text-lg font-semibold text-slate-900">Des observations, sans règles cachées</h2>
          <p className="mx-auto mt-2 max-w-xl text-sm leading-6 text-slate-500">L’assistant résume vos données, repère des tendances et propose des actions générales. Il n’applique aucun score, bonus ou objectif implicite.</p>
        </section>
      )}

      {loading && (
        <section className="card flex items-center justify-center gap-3 p-12 text-slate-500"><LoaderCircle className="animate-spin text-indigo-600" size={24} /><span className="text-sm">Lecture des tendances et préparation des recommandations…</span></section>
      )}

      {analysis && (
        <div className="space-y-6">
          <section className="rounded-2xl bg-gradient-to-br from-indigo-600 to-violet-700 p-6 text-white shadow-lg sm:p-8">
            <div className="flex items-center gap-2 text-indigo-100"><Sparkles size={18} /><h2 className="text-sm font-semibold uppercase tracking-wide">Résumé</h2></div>
            <p className="mt-4 text-lg leading-8">{analysis.summary}</p>
          </section>
          <div className="grid items-start gap-6 lg:grid-cols-2">
            <AnalysisList title="Observations" items={analysis.observations} icon={Lightbulb} color="amber" />
            <AnalysisList title="Recommandations" items={analysis.recommendations} icon={CheckCircle2} color="green" />
          </div>
          <section className="card p-5 sm:p-6">
            <div className="flex items-center gap-2"><ListTodo className="text-indigo-600" size={20} /><h2 className="font-semibold text-slate-900">Prochaines actions</h2></div>
            <ol className="mt-5 space-y-3">
              {analysis.nextActions.map((action, index) => <li key={`${index}-${action}`} className="flex items-start gap-3 rounded-xl bg-indigo-50/70 p-4 text-sm leading-6 text-slate-700"><span className="flex h-6 w-6 shrink-0 items-center justify-center rounded-full bg-indigo-600 text-xs font-bold text-white">{index + 1}</span>{action}</li>)}
            </ol>
          </section>
          <p className="text-center text-xs text-slate-400">Ces suggestions sont indicatives et reposent uniquement sur les activités de la période choisie.</p>
        </div>
      )}
    </div>
  );
}

function AnalysisList({ title, items, icon: Icon, color }: { title: string; items: string[]; icon: typeof Lightbulb; color: "amber" | "green" }) {
  return (
    <section className="card p-5 sm:p-6">
      <div className="flex items-center gap-2"><Icon className={color === "amber" ? "text-amber-500" : "text-emerald-600"} size={20} /><h2 className="font-semibold text-slate-900">{title}</h2></div>
      <ul className="mt-5 space-y-4">
        {items.map((item, index) => <li key={`${index}-${item}`} className="flex items-start gap-3 text-sm leading-6 text-slate-600"><span className={`mt-2 h-1.5 w-1.5 shrink-0 rounded-full ${color === "amber" ? "bg-amber-400" : "bg-emerald-500"}`} />{item}</li>)}
      </ul>
    </section>
  );
}
