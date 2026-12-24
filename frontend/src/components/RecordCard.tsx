"use client";

import { useState } from "react";

type Props = {
  title: string;
  badge: { label: string; style: string };
  lines: (string | null)[];
  mainAction?: { label: string; description: string; onClick: () => void };
  link?: { label: string; description: string; href: string }; // opens in a new tab
  onEdit?: () => void; // leave out if the record cannot be edited
  onDelete: () => Promise<void>;
};

const button = "rounded-full px-4 py-2 text-sm font-semibold disabled:opacity-60";

// One vaccine or medicine in a pet's list.
export default function RecordCard({ title, badge, lines, mainAction, link, onEdit, onDelete }: Props) {
  const [confirming, setConfirming] = useState(false);
  const [deleting, setDeleting] = useState(false);

  async function handleDelete() {
    setDeleting(true);
    await onDelete();
    setDeleting(false);
    setConfirming(false);
  }

  return (
    <li className="rounded-3xl border border-stone-200 bg-white p-5">
      <div className="flex flex-wrap items-center gap-3">
        <h3 className="min-w-0 break-words text-lg font-bold">{title}</h3>
        <span className={`rounded-full px-3 py-1 text-xs font-semibold ${badge.style}`}>{badge.label}</span>
      </div>
      {lines.map((line, index) => line && <p key={index} className="mt-1 break-words text-stone-700">{line}</p>)}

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
            {mainAction && (
              <button onClick={mainAction.onClick} aria-label={mainAction.description} className={`${button} bg-emerald-700 text-white hover:bg-emerald-800`}>{mainAction.label}</button>
            )}
            {link && (
              <a href={link.href} target="_blank" rel="noopener noreferrer" aria-label={link.description} className={`${button} bg-emerald-700 text-white hover:bg-emerald-800`}>{link.label}</a>
            )}
            {onEdit && (
              <button onClick={onEdit} aria-label={`Edit ${title}`} className={`${button} bg-emerald-50 text-emerald-800 hover:bg-emerald-100`}>Edit</button>
            )}
            <button onClick={() => setConfirming(true)} aria-label={`Delete ${title}`} className={`${button} text-red-700 hover:bg-red-50`}>Delete</button>
          </>
        )}
      </div>
    </li>
  );
}
