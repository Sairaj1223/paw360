"use client";

import { useEffect, useRef, useState } from "react";
import { errorMessage, GENDERS, savePet, SPECIES } from "@/lib/pets";
import type { Gender, Pet, Species } from "@/lib/pets";

const field =
  "mt-1 w-full rounded-xl border border-stone-300 bg-white px-3 py-2.5 text-base font-normal outline-none focus:border-emerald-600 focus:ring-2 focus:ring-emerald-200";

type Props = {
  pet?: Pet; // given when editing, missing when adding
  onSaved: () => void;
  onClose: () => void;
};

export default function PetForm({ pet, onSaved, onClose }: Props) {
  const dialog = useRef<HTMLDialogElement>(null);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");

  useEffect(() => {
    dialog.current?.showModal();
  }, []);

  async function handleSubmit(event: React.SubmitEvent<HTMLFormElement>) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    const text = (key: string) => String(form.get(key) ?? "").trim() || null;
    const weight = text("weightKg");

    setSaving(true);
    setError("");
    try {
      await savePet(
        {
          name: text("name") ?? "",
          species: text("species") as Species,
          breed: text("breed"),
          gender: text("gender") as Gender,
          dateOfBirth: text("dateOfBirth"),
          weightKg: weight === null ? null : Number(weight),
          notes: text("notes"),
        },
        pet?.id,
      );
      onSaved();
    } catch (problem) {
      setError(errorMessage(problem));
      setSaving(false);
    }
  }

  return (
    <dialog
      ref={dialog}
      onClose={onClose}
      aria-labelledby="pet-form-title"
      className="m-auto w-[calc(100%-2rem)] max-w-lg rounded-3xl bg-background p-6 text-foreground shadow-xl backdrop:bg-black/40"
    >
      <h2 id="pet-form-title" className="text-2xl font-bold">
        {pet ? `Edit ${pet.name}` : "Add a pet"}
      </h2>
      <form onSubmit={handleSubmit} className="mt-5 grid grid-cols-2 gap-4 text-sm font-medium">
        <label className="col-span-2">
          Name
          <input name="name" required maxLength={80} pattern=".*\S.*" title="Enter your pet's name" defaultValue={pet?.name} className={field} />
        </label>
        <label>
          Type
          <select name="species" defaultValue={pet?.species ?? "DOG"} className={field}>
            {Object.entries(SPECIES).map(([value, { label }]) => (
              <option key={value} value={value}>{label}</option>
            ))}
          </select>
        </label>
        <label>
          Gender
          <select name="gender" defaultValue={pet?.gender ?? "MALE"} className={field}>
            {Object.entries(GENDERS).map(([value, label]) => (
              <option key={value} value={value}>{label}</option>
            ))}
          </select>
        </label>
        <label className="col-span-2">
          Breed (optional)
          <input name="breed" maxLength={80} defaultValue={pet?.breed ?? ""} className={field} />
        </label>
        <label>
          Date of birth (optional)
          <input name="dateOfBirth" type="date" max={new Date().toLocaleDateString("en-CA")} defaultValue={pet?.dateOfBirth ?? ""} className={field} />
        </label>
        <label>
          Weight in kg (optional)
          <input name="weightKg" type="number" min="0.01" max="999.99" step="0.01" defaultValue={pet?.weightKg ?? ""} className={field} />
        </label>
        <label className="col-span-2">
          Notes (optional)
          <textarea name="notes" rows={3} maxLength={1000} defaultValue={pet?.notes ?? ""} className={field} />
        </label>

        {error && <p role="alert" className="col-span-2 text-red-700">{error}</p>}

        <div className="col-span-2 flex justify-end gap-3 text-base">
          <button type="button" onClick={() => dialog.current?.close()} className="rounded-full px-5 py-2.5 hover:bg-stone-200">
            Cancel
          </button>
          <button disabled={saving} className="rounded-full bg-emerald-700 px-6 py-2.5 font-semibold text-white hover:bg-emerald-800 disabled:opacity-60">
            {saving ? "Saving..." : "Save"}
          </button>
        </div>
      </form>
    </dialog>
  );
}
