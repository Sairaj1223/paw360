// Everything the website needs to talk to the pets API.
import { request } from "./api";

export const SPECIES = {
  DOG: { label: "Dog", icon: "🐶" },
  CAT: { label: "Cat", icon: "🐱" },
  BIRD: { label: "Bird", icon: "🐦" },
  RABBIT: { label: "Rabbit", icon: "🐰" },
  FISH: { label: "Fish", icon: "🐟" },
  OTHER: { label: "Other", icon: "🐾" },
} as const;

export const GENDERS = {
  MALE: "Male",
  FEMALE: "Female",
  UNKNOWN: "Not sure",
} as const;

export type Species = keyof typeof SPECIES;
export type Gender = keyof typeof GENDERS;

export type PetInput = {
  name: string;
  species: Species;
  breed: string | null;
  gender: Gender;
  dateOfBirth: string | null;
  weightKg: number | null;
  notes: string | null;
};

export type Pet = PetInput & { id: number; ageInMonths: number | null };

export async function getPets(): Promise<Pet[]> {
  return (await request("/pets")).json();
}

export async function getPet(id: number): Promise<Pet> {
  return (await request(`/pets/${id}`)).json();
}

export async function savePet(input: PetInput, id?: number): Promise<Pet> {
  const response = id
    ? await request(`/pets/${id}`, "PUT", input)
    : await request("/pets", "POST", input);
  return response.json();
}

export async function deletePet(id: number): Promise<void> {
  await request(`/pets/${id}`, "DELETE");
}

export function formatAge(months: number | null): string {
  if (months === null) return "Age not added";
  if (months < 1) return "Under 1 month";
  if (months < 12) return `${months} month${months === 1 ? "" : "s"}`;
  const years = Math.floor(months / 12);
  return `${years} year${years === 1 ? "" : "s"}`;
}

/** One line such as "3 years · Male · 24.5 kg". */
export function describePet(pet: Pet): string {
  const parts = [formatAge(pet.ageInMonths)];
  if (pet.gender !== "UNKNOWN") parts.push(GENDERS[pet.gender]);
  if (pet.weightKg !== null) parts.push(`${pet.weightKg} kg`);
  return parts.join(" · ");
}
