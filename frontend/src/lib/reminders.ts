import { request } from "./api";

export async function getEmailReminders(): Promise<boolean> {
  const settings = await (await request("/reminder-settings")).json();
  return settings.emailReminders;
}

export async function setEmailReminders(emailReminders: boolean) {
  await request("/reminder-settings", "PUT", { emailReminders });
}
