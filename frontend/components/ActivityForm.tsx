"use client";

import { useEffect, useState, type FormEvent } from "react";
import { Plus, Save, X } from "lucide-react";
import { toISODate } from "@/lib/date";
import type { Activity, ActivityInput, Group } from "@/lib/types";

export default function ActivityForm({ groups, selectedDate, activity, onSubmit, onCancel, onOpenCategories }: {
  groups: Group[];
  selectedDate: string;
  activity?: Activity | null;
  onSubmit: (input: ActivityInput) => Promise<void>;
  onCancel?: () => void;
  onOpenCategories: () => void;
}) {
  const [name, setName] = useState("");
  const [duration, setDuration] = useState("30");
  const [date, setDate] = useState(selectedDate);
  const [groupId, setGroupId] = useState("");
  const [isPositive, setIsPositive] = useState(true);
  const [priority, setPriority] = useState("1");
  const [note, setNote] = useState("");
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");

  useEffect(() => {
    setName(activity?.name ?? "");
    setDuration(String(activity?.duration ?? 30));
    setDate(activity?.date ?? selectedDate);
    setGroupId(String(activity?.groupId ?? groups[0]?.id ?? ""));
    setIsPositive(activity?.isPositive ?? true);
    setPriority(String(activity?.priority ?? 1));
    setNote(activity?.note ?? "");
    setError("");
  }, [activity, selectedDate]);

  useEffect(() => {
    setGroupId((current) => groups.some((group) => String(group.id) === current) ? current : String(groups[0]?.id ?? ""));
  }, [groups]);

  async function handleSubmit(event: FormEvent) {
    event.preventDefault();
    const minutes = Number(duration);
    if (!name.trim() || !groupId || !Number.isInteger(minutes) || minutes < 1) {
      setError("Indiquez un nom, une catégorie et une durée en minutes supérieure à zéro.");
      return;
    }

    setSaving(true);
    setError("");
    try {
      await onSubmit({
        name: name.trim(),
        duration: minutes,
        date,
        groupId: Number(groupId),
        isPositive,
        priority: Number(priority),
        note: note.trim() || undefined,
      });
      if (!activity) {
        setName("");
        setNote("");
      }
    } catch (submitError) {
      setError(submitError instanceof Error ? submitError.message : "Impossible d’enregistrer l’activité.");
    } finally {
      setSaving(false);
    }
  }

  return (
    <form onSubmit={handleSubmit} className="card p-5 sm:p-6">
      <div className="mb-5 flex items-center justify-between">
        <div>
          <h2 className="text-lg font-semibold text-slate-900">{activity ? "Modifier l’activité" : "Ajouter une activité"}</h2>
          <p className="mt-1 text-sm text-slate-500">Enregistrez simplement ce que vous avez fait.</p>
        </div>
        {activity && onCancel && (
          <button type="button" className="icon-button" onClick={onCancel} aria-label="Annuler la modification"><X size={19} /></button>
        )}
      </div>

      {groups.length === 0 ? (
        <div className="rounded-xl bg-amber-50 p-4 text-sm text-amber-800">
          Créez d’abord une catégorie pour pouvoir enregistrer une activité.
          <button type="button" onClick={onOpenCategories} className="ml-2 font-semibold underline">Gérer les catégories</button>
        </div>
      ) : (
        <>
          <div className="grid gap-4 sm:grid-cols-2">
            <div className="sm:col-span-2">
              <label className="label" htmlFor="activity-name">Activité</label>
              <input id="activity-name" className="input" value={name} onChange={(event) => setName(event.target.value)} placeholder="Ex. Réunion, lecture, course…" maxLength={120} required />
            </div>
            <div>
              <label className="label" htmlFor="activity-duration">Durée (minutes)</label>
              <input id="activity-duration" className="input" type="number" min="1" max="1440" step="1" value={duration} onChange={(event) => setDuration(event.target.value)} required />
              <p className="mt-1 text-xs text-slate-500">Exemples : 30 pour 30 min, 90 pour 1 h 30.</p>
            </div>
            <div>
              <label className="label" htmlFor="activity-date">Date</label>
              <input id="activity-date" className="input" type="date" max={toISODate()} value={date} onChange={(event) => setDate(event.target.value)} required />
            </div>
            <div>
              <label className="label" htmlFor="activity-group">Catégorie</label>
              <select id="activity-group" className="input" value={groupId} onChange={(event) => setGroupId(event.target.value)} required>
                {groups.map((group) => <option key={group.id} value={group.id}>{group.name}</option>)}
              </select>
            </div>
            <div>
              <label className="label" htmlFor="activity-priority">Importance</label>
              <select id="activity-priority" className="input" value={priority} onChange={(event) => setPriority(event.target.value)}>
                <option value="0">Faible</option>
                <option value="1">Normale</option>
                <option value="2">Élevée</option>
              </select>
            </div>
            <fieldset className="sm:col-span-2">
              <legend className="label">Type d’activité</legend>
              <div className="grid grid-cols-2 gap-2 rounded-xl bg-slate-100 p-1">
                <button type="button" onClick={() => setIsPositive(true)} className={`rounded-lg px-3 py-2 text-sm font-medium transition ${isPositive ? "bg-white text-emerald-700 shadow-sm" : "text-slate-500"}`}>Positive</button>
                <button type="button" onClick={() => setIsPositive(false)} className={`rounded-lg px-3 py-2 text-sm font-medium transition ${!isPositive ? "bg-white text-rose-700 shadow-sm" : "text-slate-500"}`}>Négative</button>
              </div>
              <p className="mt-1 text-xs text-slate-500">Ce choix sert uniquement à vos statistiques personnelles.</p>
            </fieldset>
            <div className="sm:col-span-2">
              <label className="label" htmlFor="activity-note">Note <span className="font-normal text-slate-400">(facultative)</span></label>
              <textarea id="activity-note" className="input min-h-20 resize-y" value={note} onChange={(event) => setNote(event.target.value)} maxLength={1000} placeholder="Ajouter un détail utile…" />
            </div>
          </div>

          {error && <p role="alert" className="mt-4 rounded-xl bg-rose-50 px-4 py-3 text-sm text-rose-700">{error}</p>}
          <div className="mt-5 flex flex-wrap gap-3">
            <button type="submit" className="btn-primary" disabled={saving}>
              {activity ? <Save size={17} /> : <Plus size={17} />}
              {saving ? "Enregistrement…" : activity ? "Enregistrer les modifications" : "Ajouter l’activité"}
            </button>
            {activity && onCancel && <button type="button" className="btn-secondary" onClick={onCancel}>Annuler</button>}
          </div>
        </>
      )}
    </form>
  );
}
