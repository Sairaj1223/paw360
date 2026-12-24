"use client";

import { useEffect, useRef, useState } from "react";
import type { ReactNode } from "react";
import { errorMessage } from "@/lib/api";

export const fieldStyle =
  "mt-1 w-full rounded-xl border border-stone-300 bg-white px-3 py-2.5 text-base font-normal outline-none focus:border-emerald-600 focus:ring-2 focus:ring-emerald-200";

/** Reads one field from the form. Empty fields become null. */
export type ReadField = (name: string) => string | null;

type Props = {
  title: string;
  children: ReactNode;
  onSubmit: (read: ReadField, form: FormData) => Promise<void>; // throw an Error to show its message
  onClose: () => void;
};

// The pop-up used by every form in the app.
export default function FormDialog({ title, children, onSubmit, onClose }: Props) {
  const dialog = useRef<HTMLDialogElement>(null);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");

  useEffect(() => {
    dialog.current?.showModal();
  }, []);

  async function handleSubmit(event: React.SubmitEvent<HTMLFormElement>) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    setSaving(true);
    setError("");
    try {
      await onSubmit((name) => String(form.get(name) ?? "").trim() || null, form);
    } catch (problem) {
      setError(errorMessage(problem));
      setSaving(false);
    }
  }

  return (
    <dialog
      ref={dialog}
      onClose={onClose}
      aria-labelledby="dialog-title"
      className="m-auto w-[calc(100%-2rem)] max-w-lg rounded-3xl bg-background p-6 text-foreground shadow-xl backdrop:bg-black/40"
    >
      <h2 id="dialog-title" className="text-2xl font-bold">{title}</h2>
      <form onSubmit={handleSubmit} className="mt-5 grid grid-cols-2 items-end gap-4 text-sm font-medium">
        {children}
        {error && <p role="alert" className="col-span-2 text-red-700">{error}</p>}
        <div className="col-span-2 flex justify-end gap-3 text-base">
          <button type="button" onClick={() => dialog.current?.close()} className="rounded-full px-5 py-2.5 hover:bg-stone-200">
            Cancel
          </button>
          <button disabled={saving} className="rounded-full bg-emerald-700 px-6 py-2.5 font-semibold text-white hover:bg-emerald-800 disabled:opacity-60">
            {saving ? "Saving..." : "Save"}
          </button>
        </div>
      </form>
    </dialog>
  );
}
