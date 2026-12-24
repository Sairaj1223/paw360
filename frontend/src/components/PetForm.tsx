"use client";

import FormDialog, { fieldStyle } from "@/components/FormDialog";
import type { ReadField } from "@/components/FormDialog";
import { today } from "@/lib/dates";
import { GENDERS, savePet, SPECIES } from "@/lib/pets";
import type { Gender, Pet, Species } from "@/lib/pets";

type Props = {
  pet?: Pet; // given when editing, missing when adding
  onSaved: () => void;
  onClose: () => void;
};

export default function PetForm({ pet, onSaved, onClose }: Props) {
  async function save(read: ReadField) {
    const weight = read("weightKg");
    await savePet(
      {
        name: read("name") ?? "",
        species: read("species") as Species,
        breed: read("breed"),
        gender: read("gender") as Gender,
        dateOfBirth: read("dateOfBirth"),
        weightKg: weight === null ? null : Number(weight),
        notes: read("notes"),
      },
      pet?.id,
    );
    onSaved();
  }

  return (
    <FormDialog title={pet ? `Edit ${pet.name}` : "Add a pet"} onSubmit={save} onClose={onClose}>
      <label className="col-span-2">
        Name
        <input name="name" required maxLength={80} pattern=".*\S.*" title="Enter your pet's name" defaultValue={pet?.name} className={fieldStyle} />
      </label>
      <label>
        Type
        <select name="species" defaultValue={pet?.species ?? "DOG"} className={fieldStyle}>
          {Object.entries(SPECIES).map(([value, { label }]) => (
            <option key={value} value={value}>{label}</option>
          ))}
        </select>
      </label>
      <label>
        Gender
        <select name="gender" defaultValue={pet?.gender ?? "MALE"} className={fieldStyle}>
          {Object.entries(GENDERS).map(([value, label]) => (
            <option key={value} value={value}>{label}</option>
          ))}
        </select>
      </label>
      <label className="col-span-2">
        Breed (optional)
        <input name="breed" maxLength={80} defaultValue={pet?.breed ?? ""} className={fieldStyle} />
      </label>
      <label>
        Date of birth (optional)
        <input name="dateOfBirth" type="date" max={today()} defaultValue={pet?.dateOfBirth ?? ""} className={fieldStyle} />
      </label>
      <label>
        Weight in kg (optional)
        <input name="weightKg" type="number" min="0.01" max="999.99" step="0.01" defaultValue={pet?.weightKg ?? ""} className={fieldStyle} />
      </label>
      <label className="col-span-2">
        Notes (optional)
        <textarea name="notes" rows={3} maxLength={1000} defaultValue={pet?.notes ?? ""} className={fieldStyle} />
      </label>
    </FormDialog>
  );
}
