"use client";

import { useEffect, useState, type FormEvent } from "react";
import { Check, Clock3, FolderOpen, ListChecks, Pencil, Plus, Save, Trash2, X } from "lucide-react";
import { EmptyState, StatCard } from "./UI";
import { formatDuration } from "@/lib/date";
import { summarize } from "@/lib/stats";
import type { Activity, Group, GroupInput } from "@/lib/types";

const palette = ["#6366F1", "#8B5CF6", "#06B6D4", "#10B981", "#F59E0B", "#F43F5E", "#64748B"];

export default function CategoriesView({ groups, activities, onCreate, onUpdate, onDelete }: {
  groups: Group[];
  activities: Activity[];
  onCreate: (input: GroupInput) => Promise<void>;
  onUpdate: (id: number, input: GroupInput) => Promise<void>;
  onDelete: (id: number) => Promise<void>;
}) {
  const [editing, setEditing] = useState<Group | null>(null);
  const [name, setName] = useState("");
  const [color, setColor] = useState(palette[0]);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");
  const stats = summarize(activities);

  useEffect(() => {
    setName(editing?.name ?? "");
    setColor(editing?.color ?? palette[0]);
    setError("");
  }, [editing]);

  async function handleSubmit(event: FormEvent) {
    event.preventDefault();
    if (!name.trim()) return;
    setSaving(true);
    setError("");
    try {
      const input = { name: name.trim(), color, priority: editing?.priority ?? 0.5 };
      if (editing) await onUpdate(editing.id, input);
      else await onCreate(input);
      setEditing(null);
      setName("");
      setColor(palette[0]);
    } catch (submitError) {
      setError(submitError instanceof Error ? submitError.message : "Impossible d’enregistrer la catégorie.");
    } finally {
      setSaving(false);
    }
  }

  async function handleDelete(group: Group) {
    if (!window.confirm(`Supprimer la catégorie « ${group.name} » ?`)) return;
    setError("");
    try {
      await onDelete(group.id);
      if (editing?.id === group.id) setEditing(null);
    } catch (deleteError) {
      setError(deleteError instanceof Error ? deleteError.message : "Impossible de supprimer la catégorie.");
    }
  }

  return (
    <div className="space-y-6">
      <section>
        <h1 className="text-2xl font-bold text-slate-900">Catégories</h1>
        <p className="mt-1 text-sm text-slate-500">Organisez vos activités avec des noms et des couleurs qui vous parlent.</p>
      </section>

      <section className="grid gap-4 sm:grid-cols-3">
        <StatCard title="Catégories" value={groups.length} icon={FolderOpen} />
        <StatCard title="Activités" value={stats.count} icon={ListChecks} tone="blue" />
        <StatCard title="Temps total" value={formatDuration(stats.totalMinutes)} icon={Clock3} tone="green" />
      </section>

      <form onSubmit={handleSubmit} className="card p-5 sm:p-6">
        <div className="flex items-center justify-between">
          <div>
            <h2 className="font-semibold text-slate-900">{editing ? "Modifier la catégorie" : "Nouvelle catégorie"}</h2>
            <p className="mt-1 text-sm text-slate-500">Par exemple : Travail, Études, Courses ou Loisirs.</p>
          </div>
          {editing && <button type="button" className="icon-button" onClick={() => setEditing(null)} aria-label="Annuler"><X size={18} /></button>}
        </div>
        <div className="mt-5 grid items-end gap-4 md:grid-cols-[1fr_auto_auto]">
          <div>
            <label htmlFor="category-name" className="label">Nom</label>
            <input id="category-name" className="input" value={name} onChange={(event) => setName(event.target.value)} maxLength={60} placeholder="Nom de la catégorie" required />
          </div>
          <div>
            <span className="label">Couleur</span>
            <div className="flex flex-wrap gap-2 py-1">
              {palette.map((item) => (
                <button key={item} type="button" onClick={() => setColor(item)} className="flex h-8 w-8 items-center justify-center rounded-full transition ring-offset-2 hover:scale-110" style={{ backgroundColor: item }} aria-label={`Choisir la couleur ${item}`}>
                  {color === item && <Check size={15} className="text-white" />}
                </button>
              ))}
            </div>
          </div>
          <button type="submit" className="btn-primary" disabled={saving || !name.trim()}>
            {editing ? <Save size={17} /> : <Plus size={17} />}{saving ? "Enregistrement…" : editing ? "Enregistrer" : "Ajouter"}
          </button>
        </div>
      </form>

      {error && <p role="alert" className="rounded-xl bg-rose-50 px-4 py-3 text-sm text-rose-700">{error}</p>}

      {groups.length === 0 ? (
        <section className="card"><EmptyState icon={FolderOpen} title="Aucune catégorie" description="Créez votre première catégorie avec le formulaire ci-dessus." /></section>
      ) : (
        <section className="grid gap-4 md:grid-cols-2 xl:grid-cols-3">
          {groups.map((group) => {
            const items = activities.filter((activity) => activity.groupId === group.id);
            const groupStats = summarize(items);
            return (
              <article key={group.id} className="card overflow-hidden">
                <div className="h-1.5" style={{ backgroundColor: group.color }} />
                <div className="p-5">
                  <div className="flex items-start justify-between gap-3">
                    <div className="flex min-w-0 items-center gap-3">
                      <span className="h-10 w-10 shrink-0 rounded-xl" style={{ backgroundColor: `${group.color}18`, border: `1px solid ${group.color}35` }} />
                      <div className="min-w-0">
                        <h2 className="truncate font-semibold text-slate-900">{group.name}</h2>
                        <p className="mt-0.5 text-xs text-slate-500">{groupStats.count} activité{groupStats.count > 1 ? "s" : ""}</p>
                      </div>
                    </div>
                    <div className="flex shrink-0">
                      <button className="icon-button" onClick={() => setEditing(group)} aria-label={`Modifier ${group.name}`}><Pencil size={16} /></button>
                      <button className="icon-button hover:bg-rose-50 hover:text-rose-600 disabled:hover:bg-transparent" disabled={groupStats.count > 0} title={groupStats.count > 0 ? "Déplacez ou supprimez d’abord ses activités" : "Supprimer"} onClick={() => void handleDelete(group)} aria-label={`Supprimer ${group.name}`}><Trash2 size={16} /></button>
                    </div>
                  </div>
                  <div className="mt-5 grid grid-cols-2 gap-3">
                    <div className="rounded-xl bg-slate-50 p-3"><p className="text-xs text-slate-500">Temps total</p><p className="mt-1 font-semibold text-slate-800">{formatDuration(groupStats.totalMinutes)}</p></div>
                    <div className="rounded-xl bg-slate-50 p-3"><p className="text-xs text-slate-500">Part positive</p><p className="mt-1 font-semibold text-slate-800">{groupStats.positiveRatio} %</p></div>
                  </div>
                </div>
              </article>
            );
          })}
        </section>
      )}
    </div>
  );
}
