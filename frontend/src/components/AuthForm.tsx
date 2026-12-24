"use client";

import Link from "next/link";
import { useState } from "react";
import AuthPage, { authButton, authField, authLink } from "@/components/AuthPage";
import { errorMessage } from "@/lib/api";
import { login, openFresh, register } from "@/lib/auth";

// One form for both pages. Registering also asks for a name.
export default function AuthForm({ mode }: { mode: "login" | "register" }) {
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
      openFresh("/pets");
    } catch (problem) {
      setError(errorMessage(problem));
      setSending(false);
    }
  }

  return (
    <AuthPage title={isRegister ? "Create your account" : "Log in"}>
      <form method="post" onSubmit={handleSubmit} className="mt-6 flex flex-col gap-4 text-sm font-medium">
        {isRegister && (
          <label>
            Your name
            <input name="name" required maxLength={80} pattern=".*\S.*" title="Enter your name" autoComplete="name" className={authField} />
          </label>
        )}
        <label>
          Email
          <input name="email" type="email" required maxLength={254} autoComplete="email" className={authField} />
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
            className={authField}
          />
        </label>
        {isRegister && (
          <p id="password-help" className="-mt-2 font-normal text-stone-600">Use at least 8 characters.</p>
        )}

        {error && <p role="alert" className="text-red-700">{error}</p>}

        <button disabled={sending} className={authButton}>
          {sending ? "Please wait..." : isRegister ? "Create account" : "Log in"}
        </button>
      </form>

      {!isRegister && (
        <p className="mt-6"><Link href="/forgot-password" className={authLink}>Forgot your password?</Link></p>
      )}
      <p className="mt-6 text-stone-600">
        {isRegister ? "Already have an account? " : "New to Paw360? "}
        <Link href={isRegister ? "/login" : "/register"} className={authLink}>
          {isRegister ? "Log in" : "Create an account"}
        </Link>
      </p>
    </AuthPage>
  );
}
