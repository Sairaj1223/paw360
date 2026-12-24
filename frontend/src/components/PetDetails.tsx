"use client";

import Link from "next/link";
import { useParams, useRouter } from "next/navigation";
import { useCallback, useEffect, useState } from "react";
import VaccinationForm from "@/components/VaccinationForm";
import VaccinationItem from "@/components/VaccinationItem";
import { ApiError, errorMessage, isLoggedOut } from "@/lib/api";
import { describePet, getPet, SPECIES } from "@/lib/pets";
import type { Pet } from "@/lib/pets";
import { deleteVaccination, getVaccinations } from "@/lib/vaccinations";
import type { Vaccination } from "@/lib/vaccinations";

type OpenForm = { mode: "add" | "edit" | "given"; vaccination?: Vaccination };

const clinicsNearMe = "https://www.google.com/maps/search/?api=1&query=veterinary+clinic+near+me";

export default function PetDetails() {
  const router = useRouter();
  const petId = Number(useParams<{ id: string }>().id);
  const [data, setData] = useState<{ pet: Pet; vaccinations: Vaccination[] } | null>(null);
  const [error, setError] = useState("");
  const [form, setForm] = useState<OpenForm | null>(null);

  const showProblem = useCallback(
    (problem: unknown) => {
      if (isLoggedOut(problem)) router.replace("/login");
      else if (problem instanceof ApiError && problem.status === 404) setError("We couldn't find this. It may have been deleted.");
      else setError(errorMessage(problem));
    },
    [router],
  );

  const load = useCallback(
    () =>
      Promise.all([getPet(petId), getVaccinations(petId)]).then(([pet, vaccinations]) => {
        setData({ pet, vaccinations });
        setError("");
      }, showProblem),
    [petId, showProblem],
  );

  useEffect(() => {
    load();
  }, [load]);

  async function handleDelete(id: number) {
    try {
      await deleteVaccination(petId, id);
      await load();
    } catch (problem) {
      showProblem(problem);
    }
  }

  return (
    <main className="mx-auto w-full max-w-2xl flex-1 px-5 py-8 sm:py-12">
      <Link href="/pets" className="font-semibold text-emerald-800 hover:underline">← My Pets</Link>

      {error && <p role="alert" className="mt-6 rounded-2xl bg-red-50 p-4 text-red-800">{error}</p>}
      {!data && !error && <p role="status" className="mt-6 text-stone-600">Loading...</p>}

      {data && (
        <>
          <header className="mt-6 flex items-center gap-4">
            <span className="flex size-20 shrink-0 items-center justify-center rounded-3xl bg-violet-100 text-4xl" aria-hidden="true">
              {SPECIES[data.pet.species].icon}
            </span>
            <div className="min-w-0">
              <h1 className="break-words text-3xl font-bold tracking-tight">{data.pet.name}</h1>
              <p className="text-stone-600">{data.pet.breed ?? SPECIES[data.pet.species].label}</p>
              <p className="text-sm text-stone-600">{describePet(data.pet)}</p>
            </div>
          </header>

          <section aria-labelledby="vaccinations-title" className="mt-10">
            <div className="flex flex-wrap items-center justify-between gap-3">
              <h2 id="vaccinations-title" className="text-2xl font-bold">Vaccinations</h2>
              <button onClick={() => setForm({ mode: "add" })} className="rounded-full bg-emerald-700 px-5 py-2.5 font-semibold text-white hover:bg-emerald-800">
                Add vaccine
              </button>
            </div>
            <a href={clinicsNearMe} target="_blank" rel="noopener noreferrer" className="mt-2 inline-block font-semibold text-emerald-800 underline">
              Find vets near me on Google Maps
            </a>

            {data.vaccinations.length === 0 ? (
              <p className="mt-5 rounded-3xl border border-stone-200 bg-white px-6 py-10 text-center text-stone-600">
                No vaccines yet. Add one from your vet&apos;s vaccination card.
              </p>
            ) : (
              <ul className="mt-5 flex flex-col gap-4">
                {data.vaccinations.map((vaccination) => (
                  <VaccinationItem
                    key={vaccination.id}
                    vaccination={vaccination}
                    onGiven={() => setForm({ mode: "given", vaccination })}
                    onEdit={() => setForm({ mode: "edit", vaccination })}
                    onDelete={() => handleDelete(vaccination.id)}
                  />
                ))}
              </ul>
            )}
          </section>
        </>
      )}

      {form && (
        <VaccinationForm
          petId={petId}
          mode={form.mode}
          vaccination={form.vaccination}
          onClose={() => setForm(null)}
          onSaved={() => {
            setForm(null);
            load();
          }}
        />
      )}
    </main>
  );
}
