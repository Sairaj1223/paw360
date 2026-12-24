"use client";

import { useState } from "react";
import { errorMessage } from "@/lib/api";
import { setEmailReminders } from "@/lib/reminders";

// The checkbox on My Pets that turns reminder emails on and off.
export default function ReminderSwitch({ email, startsOn }: { email: string; startsOn: boolean }) {
  const [isOn, setIsOn] = useState(startsOn);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");

  async function handleChange(next: boolean) {
    setSaving(true);
    setError("");
    try {
      await setEmailReminders(next);
      setIsOn(next);
    } catch (problem) {
      setError(errorMessage(problem));
    }
    setSaving(false);
  }

  return (
    <div className="mt-10 border-t border-stone-200 pt-6">
      <label className="flex items-start gap-3">
        <input
          type="checkbox"
          checked={isOn}
          disabled={saving}
          onChange={(event) => handleChange(event.target.checked)}
          className="mt-1 size-5 shrink-0 accent-emerald-700"
        />
        <span className="min-w-0">
          <span className="font-semibold">Email me vaccine reminders</span>
          <span className="block break-words text-sm text-stone-600">
            Sent to {email} up to 7 days before a vaccine is due, and once if it becomes overdue.
          </span>
        </span>
      </label>
      {error && <p role="alert" className="mt-2 text-sm text-red-700">{error}</p>}
    </div>
  );
}
