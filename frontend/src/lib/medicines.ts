import { request } from "./api";

export const MEDICINE_STATUS = {
  ACTIVE: { label: "Active", style: "bg-emerald-100 text-emerald-800" },
  UPCOMING: { label: "Starts later", style: "bg-amber-100 text-amber-900" },
  FINISHED: { label: "Finished", style: "bg-stone-100 text-stone-700" },
} as const;

export type MedicineInput = {
  medicineName: string;
  dose: string;
  timesPerDay: number;
  startDate: string;
  endDate: string | null;
  instructions: string | null;
};

export type Medicine = MedicineInput & {
  id: number;
  petId: number;
  status: keyof typeof MEDICINE_STATUS;
};

const url = (petId: number, id?: number) =>
  `/pets/${petId}/medicines${id ? `/${id}` : ""}`;

export async function getMedicines(petId: number): Promise<Medicine[]> {
  return (await request(url(petId))).json();
}

/** Medicines to give today, for all pets. */
export async function getTodaysMedicines(): Promise<Medicine[]> {
  return (await request("/medicines/today")).json();
}

export async function saveMedicine(petId: number, input: MedicineInput, id?: number) {
  await request(url(petId, id), id ? "PUT" : "POST", input);
}

export async function deleteMedicine(petId: number, id: number) {
  await request(url(petId, id), "DELETE");
}

/** Such as "1 tablet, 2 times a day". */
export function describeDose({ dose, timesPerDay }: Medicine): string {
  return `${dose}, ${timesPerDay === 1 ? "once" : `${timesPerDay} times`} a day`;
}
