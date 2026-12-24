"use client";

import FormDialog, { fieldStyle } from "@/components/FormDialog";
import type { ReadField } from "@/components/FormDialog";
import { today } from "@/lib/dates";
import { saveMedicine } from "@/lib/medicines";
import type { Medicine } from "@/lib/medicines";

type Props = {
  petId: number;
  medicine?: Medicine; // given when editing, missing when adding
  onSaved: () => void;
  onClose: () => void;
};

export default function MedicineForm({ petId, medicine, onSaved, onClose }: Props) {
  async function save(read: ReadField) {
    const startDate = read("startDate") ?? "";
    const endDate = read("endDate");
    if (endDate && endDate < startDate) throw new Error("The last day must be on or after the first day.");

    await saveMedicine(
      petId,
      {
        medicineName: read("medicineName") ?? "",
        dose: read("dose") ?? "",
        timesPerDay: Number(read("timesPerDay")),
        startDate,
        endDate,
        instructions: read("instructions"),
      },
      medicine?.id,
    );
    onSaved();
  }

  return (
    <FormDialog title={medicine ? `Edit ${medicine.medicineName}` : "Add a medicine"} onSubmit={save} onClose={onClose}>
      <label className="col-span-2">
        Medicine name
        <input name="medicineName" required maxLength={100} pattern=".*\S.*" title="Enter the medicine name" defaultValue={medicine?.medicineName} className={fieldStyle} />
      </label>
      <label>
        Dose
        <input name="dose" required maxLength={50} pattern=".*\S.*" title="Enter the dose" placeholder="1 tablet" defaultValue={medicine?.dose} className={fieldStyle} />
      </label>
      <label>
        Times a day
        <input name="timesPerDay" type="number" required min="1" max="24" step="1" defaultValue={medicine?.timesPerDay ?? 1} className={fieldStyle} />
      </label>
      <label>
        First day
        <input name="startDate" type="date" required defaultValue={medicine?.startDate ?? today()} className={fieldStyle} />
      </label>
      <label>
        Last day (optional)
        <input name="endDate" type="date" defaultValue={medicine?.endDate ?? ""} className={fieldStyle} />
      </label>
      <label className="col-span-2">
        Instructions (optional)
        <input name="instructions" maxLength={200} placeholder="After food" defaultValue={medicine?.instructions ?? ""} className={fieldStyle} />
      </label>
      <p className="col-span-2 font-normal text-stone-600">
        Copy the details from your vet&apos;s prescription. Ask your vet before you start, change or stop a medicine.
      </p>
    </FormDialog>
  );
}
