import type { Metadata } from "next";
import "./globals.css";

export const metadata: Metadata = {
  title: "AI Tracker — Suivi du temps",
  description: "Une application simple pour suivre ses activités et comprendre son temps.",
};

export default function RootLayout({ children }: Readonly<{ children: React.ReactNode }>) {
  return (
    <html lang="fr">
      <body>{children}</body>
    </html>
  );
}
