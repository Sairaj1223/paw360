import Link from "next/link";
import { formatDate } from "@/lib/dates";
import type { Pet } from "@/lib/pets";
import { STATUS } from "@/lib/vaccinations";
import type { Vaccination } from "@/lib/vaccinations";

// The alert box on My Pets.
export default function DueVaccines({ due, pets }: { due: Vaccination[]; pets: Pet[] }) {
  const petName = (id: number) => pets.find((pet) => pet.id === id)?.name ?? "Your pet";

  return (
    <section aria-labelledby="due-title" className="mb-8 rounded-3xl bg-violet-100 p-5">
      <h2 id="due-title" className="text-lg font-bold">Vaccines to plan</h2>
      <ul className="mt-2 divide-y divide-violet-200">
        {due.map((item) => (
          <li key={item.id}>
            <Link href={`/pets/${item.petId}`} className="flex flex-wrap items-center gap-x-3 gap-y-1 py-2.5 hover:underline">
              <span className="font-semibold">{petName(item.petId)}: {item.vaccineName}</span>
              <span className={`rounded-full px-2.5 py-0.5 text-xs font-semibold ${STATUS[item.status].style}`}>
                {STATUS[item.status].label}
              </span>
              <span className="text-sm text-stone-700">{item.nextDueOn && formatDate(item.nextDueOn)}</span>
            </Link>
          </li>
        ))}
      </ul>
    </section>
  );
}
