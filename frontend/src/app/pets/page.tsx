"use client";

import { useCallback, useEffect, useState } from "react";
import PetCard from "@/components/PetCard";
import PetForm from "@/components/PetForm";
import { deletePet, errorMessage, getPets } from "@/lib/pets";
import type { Pet } from "@/lib/pets";

const primaryButton =
  "rounded-full bg-emerald-700 px-5 py-2.5 font-semibold text-white transition-colors hover:bg-emerald-800";

export default function PetsPage() {
  const [pets, setPets] = useState<Pet[] | null>(null); // null means "still loading"
  const [error, setError] = useState("");
  const [form, setForm] = useState<{ pet?: Pet } | null>(null); // null means "closed"

  const loadPets = useCallback(
    () =>
      getPets().then(
        (list) => {
          setPets(list);
          setError("");
        },
        (problem) => setError(errorMessage(problem)),
      ),
    [],
  );

  useEffect(() => {
    loadPets();
  }, [loadPets]);

  async function handleDelete(id: number) {
    try {
      await deletePet(id);
      await loadPets();
    } catch (problem) {
      setError(errorMessage(problem));
    }
  }

  return (
    <main className="mx-auto w-full max-w-5xl flex-1 px-5 py-8 sm:py-12">
      <header className="mb-8 flex items-center justify-between gap-4">
        <h1 className="text-3xl font-bold tracking-tight">My Pets</h1>
        <button onClick={() => setForm({})} className={primaryButton}>Add pet</button>
      </header>

      {error && (
        <div role="alert" className="mb-6 flex flex-wrap items-center justify-between gap-3 rounded-2xl bg-red-50 p-4 text-red-800">
          <p>{error}</p>
          <button onClick={loadPets} className="font-semibold underline">Try again</button>
        </div>
      )}

      {pets === null && !error && <p role="status" className="text-stone-600">Loading your pets...</p>}

      {pets?.length === 0 && (
        <div className="rounded-3xl border border-stone-200 bg-white px-6 py-16 text-center">
          <p className="text-5xl" aria-hidden="true">🐾</p>
          <h2 className="mt-4 text-xl font-bold">No pets yet</h2>
          <p className="mt-1 text-stone-600">Add your first pet to get started.</p>
        </div>
      )}

      {pets && pets.length > 0 && (
        <ul className="grid gap-5 sm:grid-cols-2 lg:grid-cols-3">
          {pets.map((pet) => (
            <PetCard key={pet.id} pet={pet} onEdit={() => setForm({ pet })} onDelete={() => handleDelete(pet.id)} />
          ))}
        </ul>
      )}

      {form && (
        <PetForm
          pet={form.pet}
          onClose={() => setForm(null)}
          onSaved={() => {
            setForm(null);
            loadPets();
          }}
        />
      )}
    </main>
  );
}
