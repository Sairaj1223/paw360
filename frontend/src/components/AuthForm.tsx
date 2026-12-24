"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import { useState } from "react";
import { errorMessage } from "@/lib/api";
import { login, register } from "@/lib/auth";

const field =
  "mt-1 w-full rounded-xl border border-stone-300 bg-white px-3 py-2.5 text-base font-normal outline-none focus:border-emerald-600 focus:ring-2 focus:ring-emerald-200";

// One form for both pages. Registering also asks for a name.
export default function AuthForm({ mode }: { mode: "login" | "register" }) {
  const router = useRouter();
  const [sending, setSending] = useState(false);
  const [error, setError] = useState("");
  const isRegister = mode === "register";

  async function handleSubmit(event: React.SubmitEvent<HTMLFormElement>) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    const email = String(form.get("email")).trim();
    const password = String(form.get("password"));

    setSending(true);
    setError("");
    try {
      if (isRegister) await register(String(form.get("name")).trim(), email, password);
      else await login(email, password);
      router.replace("/pets");
    } catch (problem) {
      setError(errorMessage(problem));
      setSending(false);
    }
  }

  return (
    <main className="mx-auto flex w-full max-w-sm flex-1 flex-col justify-center px-5 py-12">
      <Link href="/" className="mb-8 text-lg font-bold text-emerald-800">🐾 Paw360</Link>
      <h1 className="text-3xl font-bold tracking-tight">
        {isRegister ? "Create your account" : "Log in"}
      </h1>

      <form method="post" onSubmit={handleSubmit} className="mt-6 flex flex-col gap-4 text-sm font-medium">
        {isRegister && (
          <label>
            Your name
            <input name="name" required maxLength={80} pattern=".*\S.*" title="Enter your name" autoComplete="name" className={field} />
          </label>
        )}
        <label>
          Email
          <input name="email" type="email" required maxLength={254} autoComplete="email" className={field} />
        </label>
        <label>
          Password
          <input
            name="password"
            type="password"
            required
            minLength={isRegister ? 8 : undefined}
            maxLength={isRegister ? 72 : undefined}
            autoComplete={isRegister ? "new-password" : "current-password"}
            aria-describedby={isRegister ? "password-help" : undefined}
            className={field}
          />
        </label>
        {isRegister && (
          <p id="password-help" className="-mt-2 font-normal text-stone-600">Use at least 8 characters.</p>
        )}

        {error && <p role="alert" className="text-red-700">{error}</p>}

        <button disabled={sending} className="mt-2 rounded-full bg-emerald-700 px-6 py-3 text-base font-semibold text-white hover:bg-emerald-800 disabled:opacity-60">
          {sending ? "Please wait..." : isRegister ? "Create account" : "Log in"}
        </button>
      </form>

      <p className="mt-6 text-stone-600">
        {isRegister ? "Already have an account? " : "New to Paw360? "}
        <Link href={isRegister ? "/login" : "/register"} className="font-semibold text-emerald-800 underline">
          {isRegister ? "Log in" : "Create an account"}
        </Link>
      </p>
    </main>
  );
}
