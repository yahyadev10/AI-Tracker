import type { Activity, ActivityInput, Group, GroupInput } from "./types";

const API_BASE = process.env.NEXT_PUBLIC_API_BASE_URL ?? "/backend/api";

async function request<T>(path: string, options: RequestInit = {}): Promise<T> {
  const response = await fetch(`${API_BASE}${path}`, {
    ...options,
    headers: {
      "Content-Type": "application/json",
      Accept: "application/json",
      ...options.headers,
    },
    cache: "no-store",
  });

  if (!response.ok) {
    let message = "Le service est momentanément indisponible.";
    try {
      const body = await response.json();
      if (typeof body.message === "string") message = body.message;
    } catch {
      // Keep the public, non-technical error message.
    }
    throw new Error(message);
  }

  if (response.status === 204) return undefined as T;
  return response.json() as Promise<T>;
}

export const api = {
  listGroups: () => request<Group[]>("/groups"),
  createGroup: (input: GroupInput) =>
    request<Group>("/groups", { method: "POST", body: JSON.stringify(input) }),
  updateGroup: (id: number, input: GroupInput) =>
    request<Group>(`/groups/${id}`, { method: "PUT", body: JSON.stringify(input) }),
  deleteGroup: (id: number) => request<void>(`/groups/${id}`, { method: "DELETE" }),

  listActivities: () => request<Activity[]>("/activities"),
  createActivity: (input: ActivityInput) =>
    request<Activity>("/activities", { method: "POST", body: JSON.stringify(input) }),
  updateActivity: (id: number, input: ActivityInput) =>
    request<Activity>(`/activities/${id}`, { method: "PUT", body: JSON.stringify(input) }),
  deleteActivity: (id: number) => request<void>(`/activities/${id}`, { method: "DELETE" }),
};
