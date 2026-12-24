"use client";

import Link from "next/link";
import { useState } from "react";
import AuthPage, { authButton, authField, authLink } from "@/components/AuthPage";
import { errorMessage } from "@/lib/api";
import { resetPassword } from "@/lib/auth";

export default function ResetPasswordForm() {
  const [status, setStatus] = useState<"idle" | "saving" | "done">("idle");
  const [error, setError] = useState("");

  async function handleSubmit(event: React.SubmitEvent<HTMLFormElement>) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    const password = String(form.get("password"));
    if (password !== form.get("repeat")) {
      setError("The two passwords are not the same.");
      return;
    }
    setStatus("saving");
    setError("");
    try {
      // The secret is the part of the link after #.
      await resetPassword(window.location.hash.slice(1), password);
      setStatus("done");
    } catch (problem) {
      setError(errorMessage(problem));
      setStatus("idle");
    }
  }

  if (status === "done") {
    return (
      <AuthPage title="Password changed">
        <p role="status" className="mt-4 text-stone-700">You&apos;ve been signed out on all your devices. Log in with your new password.</p>
        <Link href="/login" replace className={authButton}>Log in</Link>
      </AuthPage>
    );
  }

  return (
    <AuthPage title="Choose a new password">
      <form method="post" onSubmit={handleSubmit} className="mt-6 flex flex-col gap-4 text-sm font-medium">
        <label>
          New password
          <input name="password" type="password" required minLength={8} maxLength={72} autoComplete="new-password" aria-describedby="password-help" className={authField} />
        </label>
        <p id="password-help" className="-mt-2 font-normal text-stone-600">Use at least 8 characters.</p>
        <label>
          New password again
          <input name="repeat" type="password" required maxLength={72} autoComplete="new-password" className={authField} />
        </label>
        {error && <p role="alert" className="text-red-700">{error}</p>}
        <button disabled={status === "saving"} className={authButton}>
          {status === "saving" ? "Please wait..." : "Save new password"}
        </button>
      </form>
      <p className="mt-6"><Link href="/forgot-password" className={authLink}>Get a new link</Link></p>
    </AuthPage>
  );
}
