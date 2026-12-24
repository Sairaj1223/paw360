"use client";

import Link from "next/link";
import { useState } from "react";
import AuthPage, { authButton } from "@/components/AuthPage";
import { errorMessage } from "@/lib/api";
import { verifyEmail } from "@/lib/auth";

// Uses a button, because some mail apps open links by themselves to scan them.
export default function VerifyEmail() {
  const [status, setStatus] = useState<"idle" | "saving" | "done">("idle");
  const [error, setError] = useState("");

  async function handleClick() {
    setStatus("saving");
    setError("");
    try {
      await verifyEmail(window.location.hash.slice(1));
      setStatus("done");
    } catch (problem) {
      setError(errorMessage(problem));
      setStatus("idle");
    }
  }

  if (status === "done") {
    return (
      <AuthPage title="Email confirmed">
        <p role="status" className="mt-4 text-stone-700">Thank you. Paw360 can now send you reminders.</p>
        <Link href="/pets" replace className={authButton}>Go to My Pets</Link>
      </AuthPage>
    );
  }

  return (
    <AuthPage title="Confirm your email">
      <p className="mt-4 text-stone-700">Press the button to finish.</p>
      {error && <p role="alert" className="mt-4 text-red-700">{error} You can ask for a new one on My Pets.</p>}
      <button onClick={handleClick} disabled={status === "saving"} className={authButton}>
        {status === "saving" ? "Please wait..." : "Confirm my email"}
      </button>
    </AuthPage>
  );
}
