import Link from "next/link";
import type { ReactNode } from "react";

export const authField =
  "mt-1 w-full rounded-xl border border-stone-300 bg-white px-3 py-2.5 text-base font-normal outline-none focus:border-emerald-600 focus:ring-2 focus:ring-emerald-200";
export const authButton =
  "mt-2 rounded-full bg-emerald-700 px-6 py-3 text-center text-base font-semibold text-white hover:bg-emerald-800 disabled:opacity-60";
export const authLink = "font-semibold text-emerald-800 underline";

// The layout shared by login, register and the other account pages.
export default function AuthPage({ title, children }: { title: string; children: ReactNode }) {
  return (
    <main className="mx-auto flex w-full max-w-sm flex-1 flex-col justify-center px-5 py-12">
      <Link href="/" className="mb-8 text-lg font-bold text-emerald-800">🐾 Paw360</Link>
      <h1 className="text-3xl font-bold tracking-tight">{title}</h1>
      {children}
    </main>
  );
}
