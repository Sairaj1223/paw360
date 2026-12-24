"use client";

import FormDialog, { fieldStyle } from "@/components/FormDialog";
import type { ReadField } from "@/components/FormDialog";
import { today } from "@/lib/dates";
import { markDoseGiven, saveVaccination } from "@/lib/vaccinations";
import type { Vaccination } from "@/lib/vaccinations";

type Props = {
  petId: number;
  mode: "add" | "edit" | "given";
  vaccination?: Vaccination; // missing only when adding
  onSaved: () => void;
  onClose: () => void;
};

export default function VaccinationForm({ petId, mode, vaccination, onSaved, onClose }: Props) {
  const isGiven = mode === "given";

  async function save(read: ReadField) {
    const givenOn = read("givenOn");
    const nextDueOn = read("nextDueOn");
    if (!givenOn && !nextDueOn) throw new Error("Add the date given, the next due date, or both.");
    if (givenOn && nextDueOn && nextDueOn <= givenOn) {
      throw new Error("The next due date must be after the date given.");
    }

    if (isGiven && vaccination && givenOn) {
      if (vaccination.givenOn && givenOn < vaccination.givenOn) {
        throw new Error("This date is before the last dose.");
      }
      await markDoseGiven(petId, vaccination.id, givenOn, nextDueOn);
    } else {
      await saveVaccination(
        petId,
        { vaccineName: read("vaccineName") ?? "", givenOn, nextDueOn, notes: read("notes") },
        vaccination?.id,
      );
    }
    onSaved();
  }

  const titles = {
    add: "Add a vaccine",
    edit: `Edit ${vaccination?.vaccineName}`,
    given: `${vaccination?.vaccineName} given`,
  };

  return (
    <FormDialog title={titles[mode]} onSubmit={save} onClose={onClose}>
      {!isGiven && (
        <label className="col-span-2">
          Vaccine name
          <input name="vaccineName" required maxLength={100} pattern=".*\S.*" title="Enter the vaccine name" placeholder="For example, Rabies" defaultValue={vaccination?.vaccineName} className={fieldStyle} />
        </label>
      )}
      <label>
        Date given{!isGiven && " (if given)"}
        <input name="givenOn" type="date" required={isGiven} max={today()} defaultValue={isGiven ? today() : (vaccination?.givenOn ?? "")} className={fieldStyle} />
      </label>
      <label>
        Next due date
        <input name="nextDueOn" type="date" defaultValue={isGiven ? "" : (vaccination?.nextDueOn ?? "")} className={fieldStyle} />
      </label>
      <p className="col-span-2 font-normal text-stone-600">
        Use the next due date your vet gave you. Paw360 does not decide vaccine schedules.
      </p>
      {!isGiven && (
        <label className="col-span-2">
          Notes (optional)
          <textarea name="notes" rows={2} maxLength={500} defaultValue={vaccination?.notes ?? ""} className={fieldStyle} />
        </label>
      )}
    </FormDialog>
  );
}
