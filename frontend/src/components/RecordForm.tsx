"use client";

import FormDialog, { fieldStyle } from "@/components/FormDialog";
import type { ReadField } from "@/components/FormDialog";
import { today } from "@/lib/dates";
import { MAX_FILE_MB, RECORD_TYPES, uploadRecord } from "@/lib/records";

type Props = { petId: number; onSaved: () => void; onClose: () => void };

export default function RecordForm({ petId, onSaved, onClose }: Props) {
  async function save(_read: ReadField, form: FormData) {
    const file = form.get("file");
    if (file instanceof File && file.size > MAX_FILE_MB * 1024 * 1024) {
      throw new Error(`This file is too big. The limit is ${MAX_FILE_MB} MB.`);
    }
    await uploadRecord(petId, form);
    onSaved();
  }

  return (
    <FormDialog title="Add a medical record" onSubmit={save} onClose={onClose}>
      <label className="col-span-2">
        Title
        <input name="title" required maxLength={100} pattern=".*\S.*" title="Enter a title" placeholder="For example, Blood test" className={fieldStyle} />
      </label>
      <label>
        Type
        <select name="type" className={fieldStyle}>
          {Object.entries(RECORD_TYPES).map(([value, label]) => (
            <option key={value} value={value}>{label}</option>
          ))}
        </select>
      </label>
      <label>
        Date on the document
        <input name="recordDate" type="date" required max={today()} defaultValue={today()} className={fieldStyle} />
      </label>
      <label className="col-span-2">
        File
        <input
          name="file"
          type="file"
          required
          accept=".pdf,.jpg,.jpeg,.png"
          aria-describedby="file-help"
          className={`${fieldStyle} file:mr-3 file:rounded-full file:border-0 file:bg-emerald-50 file:px-4 file:py-1.5 file:font-semibold file:text-emerald-800`}
        />
      </label>
      <p id="file-help" className="col-span-2 font-normal text-stone-600">
        PDF, JPG or PNG, up to {MAX_FILE_MB} MB.
      </p>
    </FormDialog>
  );
}
