"use client";

import { useState } from "react";
import { formatDate } from "@/lib/dates";
import { STATUS } from "@/lib/vaccinations";
import type { Vaccination } from "@/lib/vaccinations";

type Props = {
  vaccination: Vaccination;
  onGiven: () => void;
  onEdit: () => void;
  onDelete: () => Promise<void>;
};

const button = "rounded-full px-4 py-2 text-sm font-semibold disabled:opacity-60";

export default function VaccinationItem({ vaccination, onGiven, onEdit, onDelete }: Props) {
  const [confirming, setConfirming] = useState(false);
  const [deleting, setDeleting] = useState(false);
  const { vaccineName, givenOn, nextDueOn, notes, status } = vaccination;

  async function handleDelete() {
    setDeleting(true);
    await onDelete();
    setDeleting(false);
    setConfirming(false);
  }

  return (
    <li className="rounded-3xl border border-stone-200 bg-white p-5">
      <div className="flex flex-wrap items-center gap-3">
        <h3 className="break-words text-lg font-bold">{vaccineName}</h3>
        <span className={`rounded-full px-3 py-1 text-xs font-semibold ${STATUS[status].style}`}>{STATUS[status].label}</span>
      </div>
      <p className="mt-1 text-stone-700">
        {[givenOn && `Given ${formatDate(givenOn)}`, nextDueOn && `Next due ${formatDate(nextDueOn)}`].filter(Boolean).join(" · ")}
      </p>
      {notes && <p className="mt-1 break-words text-sm text-stone-600">{notes}</p>}

      <div className="mt-4 flex flex-wrap items-center gap-2">
        {confirming ? (
          <>
            <p className="w-full text-sm font-medium">Delete this record? This can&apos;t be undone.</p>
            <button onClick={handleDelete} disabled={deleting} className={`${button} bg-red-700 text-white hover:bg-red-800`}>
              {deleting ? "Deleting..." : "Yes, delete"}
            </button>
            <button onClick={() => setConfirming(false)} disabled={deleting} className={`${button} hover:bg-stone-100`}>Keep</button>
          </>
        ) : (
          <>
            {nextDueOn && (
              <button onClick={onGiven} aria-label={`Mark ${vaccineName} as given`} className={`${button} bg-emerald-700 text-white hover:bg-emerald-800`}>Mark as given</button>
            )}
            <button onClick={onEdit} aria-label={`Edit ${vaccineName}`} className={`${button} bg-emerald-50 text-emerald-800 hover:bg-emerald-100`}>Edit</button>
            <button onClick={() => setConfirming(true)} aria-label={`Delete ${vaccineName}`} className={`${button} text-red-700 hover:bg-red-50`}>Delete</button>
          </>
        )}
      </div>
    </li>
  );
}
