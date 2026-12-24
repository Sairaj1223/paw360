"use client";

import { useState } from "react";
import { formatAge, GENDERS, SPECIES } from "@/lib/pets";
import type { Pet } from "@/lib/pets";

type Props = {
  pet: Pet;
  onEdit: () => void;
  onDelete: () => Promise<void>;
};

export default function PetCard({ pet, onEdit, onDelete }: Props) {
  const [confirming, setConfirming] = useState(false);
  const [deleting, setDeleting] = useState(false);
  const species = SPECIES[pet.species];
  const button = "rounded-full px-4 py-2 text-sm font-semibold";

  async function handleDelete() {
    setDeleting(true);
    await onDelete();
    setDeleting(false);
    setConfirming(false);
  }

  return (
    <li className="flex flex-col gap-4 rounded-3xl border border-stone-200 bg-white p-5">
      <div className="flex items-center gap-4">
        <span className="flex size-16 shrink-0 items-center justify-center rounded-2xl bg-violet-100 text-3xl" aria-hidden="true">
          {species.icon}
        </span>
        <div className="min-w-0">
          <h2 className="truncate text-xl font-bold">{pet.name}</h2>
          <p className="truncate text-stone-600">{pet.breed ?? species.label}</p>
        </div>
      </div>

      <p className="text-sm text-stone-700">
        {[formatAge(pet.ageInMonths), GENDERS[pet.gender] === "Not sure" ? null : GENDERS[pet.gender], pet.weightKg && `${pet.weightKg} kg`]
          .filter(Boolean)
          .join(" · ")}
      </p>
      {pet.notes && <p className="line-clamp-3 break-words text-sm text-stone-600">{pet.notes}</p>}

      <div className="mt-auto flex flex-wrap items-center gap-2">
        {confirming ? (
          <>
            <p className="w-full text-sm font-medium">Delete {pet.name}? This can&apos;t be undone.</p>
            <button onClick={handleDelete} disabled={deleting} className={`${button} bg-red-700 text-white hover:bg-red-800 disabled:opacity-60`}>
              {deleting ? "Deleting..." : "Delete"}
            </button>
            <button onClick={() => setConfirming(false)} disabled={deleting} className={`${button} hover:bg-stone-100`}>Keep</button>
          </>
        ) : (
          <>
            <button onClick={onEdit} aria-label={`Edit ${pet.name}`} className={`${button} bg-emerald-50 text-emerald-800 hover:bg-emerald-100`}>Edit</button>
            <button onClick={() => setConfirming(true)} aria-label={`Delete ${pet.name}`} className={`${button} text-red-700 hover:bg-red-50`}>Delete</button>
          </>
        )}
      </div>
    </li>
  );
}
