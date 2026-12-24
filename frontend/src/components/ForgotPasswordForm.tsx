"use client";

import Link from "next/link";
import { useState } from "react";
import AuthPage, { authButton, authField, authLink } from "@/components/AuthPage";
import { errorMessage } from "@/lib/api";
import { forgotPassword } from "@/lib/auth";

export default function ForgotPasswordForm() {
  const [status, setStatus] = useState<"idle" | "sending" | "sent">("idle");
  const [error, setError] = useState("");

  async function handleSubmit(event: React.SubmitEvent<HTMLFormElement>) {
    event.preventDefault();
    const email = String(new FormData(event.currentTarget).get("email")).trim();
    setStatus("sending");
    setError("");
    try {
      await forgotPassword(email);
      setStatus("sent");
    } catch (problem) {
      setError(errorMessage(problem));
      setStatus("idle");
    }
  }

  if (status === "sent") {
    return (
      <AuthPage title="Check your email">
        <p role="status" className="mt-4 text-stone-700">
          If this email has an account, we&apos;ve sent a link to choose a new password. It works for 30 minutes. Check your Spam folder too.
        </p>
        <p className="mt-6 flex flex-wrap gap-x-6 gap-y-2">
          <Link href="/login" className={authLink}>Back to log in</Link>
          <button onClick={() => setStatus("idle")} className={authLink}>Use a different email</button>
        </p>
      </AuthPage>
    );
  }

  return (
    <AuthPage title="Forgot your password?">
      <form method="post" onSubmit={handleSubmit} className="mt-6 flex flex-col gap-4 text-sm font-medium">
        <label>
          Email
          <input name="email" type="email" required maxLength={254} autoComplete="email" className={authField} />
        </label>
        {error && <p role="alert" className="text-red-700">{error}</p>}
        <button disabled={status === "sending"} className={authButton}>
          {status === "sending" ? "Please wait..." : "Email me a link"}
        </button>
      </form>
      <p className="mt-6"><Link href="/login" className={authLink}>Back to log in</Link></p>
    </AuthPage>
  );
}
