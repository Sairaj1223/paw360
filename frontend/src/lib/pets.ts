// Everything the website needs to talk to the pets API.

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

async function send(path: string, method = "GET", body?: PetInput) {
  const response = await fetch(`/api/pets${path}`, {
    method,
    headers: body ? { "Content-Type": "application/json" } : undefined,
    body: body ? JSON.stringify(body) : undefined,
  });
  if (response.status === 400) {
    throw new Error("Some details are not valid. Please check the form.");
  }
  if (response.status === 404) {
    throw new Error("This pet no longer exists. Please refresh the page.");
  }
  if (!response.ok) {
    throw new Error("Could not reach the server. Is the backend running?");
  }
  return response;
}

export async function getPets(): Promise<Pet[]> {
  return (await send("")).json();
}

export async function savePet(input: PetInput, id?: number): Promise<Pet> {
  const response = id
    ? await send(`/${id}`, "PUT", input)
    : await send("", "POST", input);
  return response.json();
}

export async function deletePet(id: number): Promise<void> {
  await send(`/${id}`, "DELETE");
}

export function formatAge(months: number | null): string {
  if (months === null) return "Age not added";
  if (months < 1) return "Under 1 month";
  if (months < 12) return `${months} month${months === 1 ? "" : "s"}`;
  const years = Math.floor(months / 12);
  return `${years} year${years === 1 ? "" : "s"}`;
}

export function errorMessage(error: unknown): string {
  // fetch throws a TypeError when it cannot connect at all.
  if (error instanceof TypeError) return "Could not connect. Please try again.";
  return error instanceof Error ? error.message : "Something went wrong.";
}
