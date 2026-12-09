import type { LucideIcon } from "lucide-react";
import { LoaderCircle } from "lucide-react";

const tones = {
  indigo: "bg-indigo-50 text-indigo-600",
  green: "bg-emerald-50 text-emerald-600",
  blue: "bg-sky-50 text-sky-600",
  amber: "bg-amber-50 text-amber-600",
};

export function StatCard({ title, value, detail, icon: Icon, tone = "indigo" }: {
  title: string;
  value: string | number;
  detail?: string;
  icon: LucideIcon;
  tone?: keyof typeof tones;
}) {
  return (
    <div className="card p-5">
      <div className="flex items-start justify-between gap-4">
        <div>
          <p className="text-sm font-medium text-slate-500">{title}</p>
          <p className="mt-2 text-2xl font-bold tracking-tight text-slate-900">{value}</p>
          {detail && <p className="mt-1 text-xs text-slate-500">{detail}</p>}
        </div>
        <span className={`rounded-xl p-2.5 ${tones[tone]}`}><Icon size={20} /></span>
      </div>
    </div>
  );
}

export function EmptyState({ icon: Icon, title, description }: {
  icon: LucideIcon;
  title: string;
  description: string;
}) {
  return (
    <div className="flex flex-col items-center px-6 py-12 text-center">
      <span className="rounded-2xl bg-slate-100 p-4 text-slate-400"><Icon size={28} /></span>
      <h3 className="mt-4 font-semibold text-slate-800">{title}</h3>
      <p className="mt-1 max-w-sm text-sm text-slate-500">{description}</p>
    </div>
  );
}

export function LoadingScreen() {
  return (
    <main className="flex min-h-screen items-center justify-center">
      <div className="text-center text-slate-500">
        <LoaderCircle className="mx-auto animate-spin text-indigo-600" size={32} />
        <p className="mt-3 text-sm">Chargement de vos activités…</p>
      </div>
    </main>
  );
}
