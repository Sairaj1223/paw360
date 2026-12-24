import { request } from "./api";

export const clinicsNearMe = "https://www.google.com/maps/search/?api=1&query=veterinary+clinic+near+me";

export const STATUS = {
  OVERDUE: { label: "Overdue", style: "bg-red-100 text-red-800" },
  DUE_SOON: { label: "Due soon", style: "bg-amber-100 text-amber-900" },
  UP_TO_DATE: { label: "Up to date", style: "bg-emerald-100 text-emerald-800" },
  NO_DUE_DATE: { label: "Given", style: "bg-stone-100 text-stone-700" },
} as const;

export type VaccinationInput = {
  vaccineName: string;
  givenOn: string | null;
  nextDueOn: string | null;
  notes: string | null;
};

export type Vaccination = VaccinationInput & {
  id: number;
  petId: number;
  status: keyof typeof STATUS;
};

const url = (petId: number, id?: number) =>
  `/pets/${petId}/vaccinations${id ? `/${id}` : ""}`;

export async function getVaccinations(petId: number): Promise<Vaccination[]> {
  return (await request(url(petId))).json();
}

/** Overdue and due-soon vaccines for all pets. */
export async function getDueVaccinations(): Promise<Vaccination[]> {
  return (await request("/vaccinations/due")).json();
}

export async function saveVaccination(petId: number, input: VaccinationInput, id?: number) {
  await request(url(petId, id), id ? "PUT" : "POST", input);
}

export async function markDoseGiven(petId: number, id: number, givenOn: string, nextDueOn: string | null) {
  await request(`${url(petId, id)}/given`, "POST", { givenOn, nextDueOn });
}

export async function deleteVaccination(petId: number, id: number) {
  await request(url(petId, id), "DELETE");
}
