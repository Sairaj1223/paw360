import { request } from "./api";

export const RECORD_TYPES = {
  PRESCRIPTION: "Prescription",
  TEST_REPORT: "Test report",
  VACCINE_CARD: "Vaccine card",
  INVOICE: "Invoice",
  OTHER: "Other",
} as const;

export const MAX_FILE_MB = 10;

export type MedicalRecord = {
  id: number;
  title: string;
  type: keyof typeof RECORD_TYPES;
  recordDate: string;
  fileName: string;
  sizeBytes: number;
};

export async function getRecords(petId: number): Promise<MedicalRecord[]> {
  return (await request(`/pets/${petId}/records`)).json();
}

/** The form has the fields title, type, recordDate and file. */
export async function uploadRecord(petId: number, form: FormData) {
  await request(`/pets/${petId}/records`, "POST", form);
}

export async function deleteRecord(petId: number, id: number) {
  await request(`/pets/${petId}/records/${id}`, "DELETE");
}

export function fileUrl(petId: number, id: number): string {
  return `/api/pets/${petId}/records/${id}/file`;
}

export function formatSize(bytes: number): string {
  const kb = bytes / 1024;
  return kb < 1024 ? `${Math.max(1, Math.round(kb))} KB` : `${(kb / 1024).toFixed(1)} MB`;
}
