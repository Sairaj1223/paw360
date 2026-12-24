"use client";

import Link from "next/link";
import { useParams } from "next/navigation";
import { useCallback, useEffect, useState } from "react";
import MedicineForm from "@/components/MedicineForm";
import RecordCard from "@/components/RecordCard";
import RecordForm from "@/components/RecordForm";
import VaccinationForm from "@/components/VaccinationForm";
import VaccinationItem from "@/components/VaccinationItem";
import { ApiError, errorMessage, isLoggedOut } from "@/lib/api";
import { openFresh } from "@/lib/auth";
import { formatDate } from "@/lib/dates";
import { deleteMedicine, describeDose, getMedicines, MEDICINE_STATUS } from "@/lib/medicines";
import type { Medicine } from "@/lib/medicines";
import { describePet, getPet, SPECIES } from "@/lib/pets";
import type { Pet } from "@/lib/pets";
import { deleteRecord, fileUrl, formatSize, getRecords, RECORD_TYPES } from "@/lib/records";
import type { MedicalRecord } from "@/lib/records";
import { clinicsNearMe, deleteVaccination, getVaccinations } from "@/lib/vaccinations";
import type { Vaccination } from "@/lib/vaccinations";

type OpenForm =
  | { type: "vaccination"; mode: "add" | "edit" | "given"; vaccination?: Vaccination }
  | { type: "medicine"; medicine?: Medicine }
  | { type: "record" };

type Data = { pet: Pet; medicines: Medicine[]; vaccinations: Vaccination[]; records: MedicalRecord[] };

const addButton = "rounded-full bg-emerald-700 px-5 py-2.5 font-semibold text-white hover:bg-emerald-800";
const emptyBox = "mt-5 rounded-3xl border border-stone-200 bg-white px-6 py-10 text-center text-stone-600";

export default function PetDetails() {
  const petId = Number(useParams<{ id: string }>().id);
  const [data, setData] = useState<Data | null>(null);
  const [error, setError] = useState("");
  const [form, setForm] = useState<OpenForm | null>(null);

  const showProblem = useCallback(
    (problem: unknown) => {
      if (isLoggedOut(problem)) openFresh("/login");
      else if (problem instanceof ApiError && problem.status === 404) setError("We couldn't find this. It may have been deleted.");
      else setError(errorMessage(problem));
    },
    [],
  );

  const load = useCallback(
    () =>
      Promise.all([getPet(petId), getMedicines(petId), getVaccinations(petId), getRecords(petId)]).then(
        ([pet, medicines, vaccinations, records]) => {
          setData({ pet, medicines, vaccinations, records });
          setError("");
        },
        showProblem,
      ),
    [petId, showProblem],
  );

  useEffect(() => {
    load();
  }, [load]);

  async function handleDelete(deleteItem: (petId: number, id: number) => Promise<void>, id: number) {
    try {
      await deleteItem(petId, id);
      await load();
    } catch (problem) {
      showProblem(problem);
    }
  }

  function closeForm() {
    setForm(null);
  }

  function handleSaved() {
    closeForm();
    load();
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

          <Link href={`/pets/${petId}/assistant`} className="mt-6 flex items-center justify-between gap-4 rounded-3xl bg-violet-100 p-5 hover:bg-violet-200">
            <span>
              <span className="block font-bold">Ask the AI assistant</span>
              <span className="text-sm text-stone-700">Food, grooming, behaviour and vet visits</span>
            </span>
            <span aria-hidden="true">→</span>
          </Link>

          <section aria-labelledby="medicines-title" className="mt-10">
            <div className="flex flex-wrap items-center justify-between gap-3">
              <h2 id="medicines-title" className="text-2xl font-bold">Medicines</h2>
              <button onClick={() => setForm({ type: "medicine" })} className={addButton}>Add medicine</button>
            </div>

            {data.medicines.length === 0 ? (
              <p className={emptyBox}>No medicines yet. Add one from your vet&apos;s prescription.</p>
            ) : (
              <ul className="mt-5 flex flex-col gap-4">
                {data.medicines.map((medicine) => (
                  <RecordCard
                    key={medicine.id}
                    title={medicine.medicineName}
                    badge={MEDICINE_STATUS[medicine.status]}
                    lines={[
                      describeDose(medicine),
                      medicine.endDate
                        ? `${formatDate(medicine.startDate)} to ${formatDate(medicine.endDate)}`
                        : `From ${formatDate(medicine.startDate)}, no end date`,
                      medicine.instructions,
                    ]}
                    onEdit={() => setForm({ type: "medicine", medicine })}
                    onDelete={() => handleDelete(deleteMedicine, medicine.id)}
                  />
                ))}
              </ul>
            )}
          </section>

          <section aria-labelledby="vaccinations-title" className="mt-10">
            <div className="flex flex-wrap items-center justify-between gap-3">
              <h2 id="vaccinations-title" className="text-2xl font-bold">Vaccinations</h2>
              <button onClick={() => setForm({ type: "vaccination", mode: "add" })} className={addButton}>
                Add vaccine
              </button>
            </div>
            <a href={clinicsNearMe} target="_blank" rel="noopener noreferrer" className="mt-2 inline-block font-semibold text-emerald-800 underline">
              Find vets near me on Google Maps
            </a>

            {data.vaccinations.length === 0 ? (
              <p className={emptyBox}>
                No vaccines yet. Add one from your vet&apos;s vaccination card.
              </p>
            ) : (
              <ul className="mt-5 flex flex-col gap-4">
                {data.vaccinations.map((vaccination) => (
                  <VaccinationItem
                    key={vaccination.id}
                    vaccination={vaccination}
                    onGiven={() => setForm({ type: "vaccination", mode: "given", vaccination })}
                    onEdit={() => setForm({ type: "vaccination", mode: "edit", vaccination })}
                    onDelete={() => handleDelete(deleteVaccination, vaccination.id)}
                  />
                ))}
              </ul>
            )}
          </section>

          <section aria-labelledby="records-title" className="mt-10">
            <div className="flex flex-wrap items-center justify-between gap-3">
              <h2 id="records-title" className="text-2xl font-bold">Medical records</h2>
              <button onClick={() => setForm({ type: "record" })} className={addButton}>Add record</button>
            </div>

            {data.records.length === 0 ? (
              <p className={emptyBox}>No records yet. Add a photo or PDF of a prescription or report.</p>
            ) : (
              <ul className="mt-5 flex flex-col gap-4">
                {data.records.map((record) => (
                  <RecordCard
                    key={record.id}
                    title={record.title}
                    badge={{ label: RECORD_TYPES[record.type], style: "bg-violet-100 text-violet-900" }}
                    lines={[formatDate(record.recordDate), `${record.fileName} (${formatSize(record.sizeBytes)})`]}
                    link={{ label: "Open file", description: `Open ${record.title}`, href: fileUrl(petId, record.id) }}
                    onDelete={() => handleDelete(deleteRecord, record.id)}
                  />
                ))}
              </ul>
            )}
          </section>
        </>
      )}

      {form?.type === "medicine" && (
        <MedicineForm petId={petId} medicine={form.medicine} onClose={closeForm} onSaved={handleSaved} />
      )}
      {form?.type === "record" && <RecordForm petId={petId} onClose={closeForm} onSaved={handleSaved} />}
      {form?.type === "vaccination" && (
        <VaccinationForm petId={petId} mode={form.mode} vaccination={form.vaccination} onClose={closeForm} onSaved={handleSaved} />
      )}
    </main>
  );
}
