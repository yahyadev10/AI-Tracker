export type Group = {
  id: number;
  name: string;
  color: string;
  priority: number;
  activityCount?: number;
  totalDuration?: number;
};

export type Activity = {
  id: number;
  name: string;
  rawText?: string | null;
  note?: string | null;
  duration: number;
  date: string;
  isPositive: boolean;
  priority: number;
  groupId: number;
  groupName: string;
  groupColor: string;
  createdAt?: string;
  updatedAt?: string;
};

export type ActivityInput = {
  name: string;
  duration: number;
  date: string;
  isPositive: boolean;
  priority: number;
  groupId: number;
  note?: string;
};

export type GroupInput = {
  name: string;
  color: string;
  priority: number;
};

export type PeriodKey = "7d" | "30d" | "12m";

export type AIAnalysis = {
  summary: string;
  observations: string[];
  recommendations: string[];
  nextActions: string[];
};
