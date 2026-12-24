"use client";

import { useState } from "react";
import { errorMessage } from "@/lib/api";
import { sendVerification } from "@/lib/auth";

// Shown on My Pets until the user confirms their email.
export default function VerifyNotice({ email }: { email: string }) {
  const [status, setStatus] = useState<"idle" | "sending" | "sent">("idle");
  const [error, setError] = useState("");

  async function handleClick() {
    setStatus("sending");
    setError("");
    try {
      await sendVerification();
      setStatus("sent");
    } catch (problem) {
      setError(errorMessage(problem));
      setStatus("idle");
    }
  }

  return (
    <section aria-labelledby="verify-title" className="mb-8 rounded-3xl bg-amber-50 p-5">
      <h2 id="verify-title" className="font-bold">Confirm your email</h2>
      <p className="mt-1 break-words text-sm text-stone-700">
        Open the link we sent to {email}. Reminders start after you confirm.
      </p>
      {status === "sent" ? (
        <p role="status" className="mt-3 text-sm font-semibold">Sent. Check your inbox and Spam folder.</p>
      ) : (
        <button onClick={handleClick} disabled={status === "sending"} className="mt-3 text-sm font-semibold text-emerald-800 underline disabled:opacity-60">
          {status === "sending" ? "Sending..." : "Send the link again"}
        </button>
      )}
      {error && <p role="alert" className="mt-2 text-sm text-red-700">{error}</p>}
    </section>
  );
}
