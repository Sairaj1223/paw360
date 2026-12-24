import Link from "next/link";
import { describeDose } from "@/lib/medicines";
import type { Medicine } from "@/lib/medicines";
import type { Pet } from "@/lib/pets";

// The list on My Pets.
export default function TodaysMedicines({ medicines, pets }: { medicines: Medicine[]; pets: Pet[] }) {
  const petName = (id: number) => pets.find((pet) => pet.id === id)?.name ?? "Your pet";

  return (
    <section aria-labelledby="medicines-today-title" className="mb-8 rounded-3xl bg-emerald-50 p-5">
      <h2 id="medicines-today-title" className="text-lg font-bold">Medicines for today</h2>
      <ul className="mt-2 divide-y divide-emerald-200">
        {medicines.map((medicine) => (
          <li key={medicine.id}>
            <Link href={`/pets/${medicine.petId}`} className="flex flex-wrap items-center gap-x-3 gap-y-1 py-2.5 hover:underline">
              <span className="font-semibold">{petName(medicine.petId)}: {medicine.medicineName}</span>
              <span className="text-sm text-stone-700">
                {[describeDose(medicine), medicine.instructions].filter(Boolean).join(" · ")}
              </span>
            </Link>
          </li>
        ))}
      </ul>
    </section>
  );
}
