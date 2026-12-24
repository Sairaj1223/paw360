import { ApiError, request } from "./api";

export type User = { name: string; email: string; emailVerified: boolean };

export async function getMe(): Promise<User> {
  return (await request("/auth/me")).json();
}

export async function login(email: string, password: string): Promise<void> {
  try {
    await request("/auth/login", "POST", new URLSearchParams({ email, password }));
  } catch (error) {
    if (error instanceof ApiError && error.status === 401) {
      throw new Error("Wrong email or password.");
    }
    throw error;
  }
}

export async function register(name: string, email: string, password: string): Promise<void> {
  try {
    await request("/auth/register", "POST", { name, email, password });
  } catch (error) {
    if (error instanceof ApiError && error.status === 409) {
      throw new Error("This email already has an account. Please log in.");
    }
    throw error;
  }
  await login(email, password);
}

export async function logout(): Promise<void> {
  await request("/auth/logout", "POST");
}

export async function sendVerification(): Promise<void> {
  await request("/auth/send-verification", "POST");
}

export async function verifyEmail(token: string): Promise<void> {
  await request("/auth/verify-email", "POST", { token });
}

export async function forgotPassword(email: string): Promise<void> {
  await request("/auth/forgot-password", "POST", { email });
}

export async function resetPassword(token: string, password: string): Promise<void> {
  await request("/auth/reset-password", "POST", { token, password });
}

/**
 * Loads a page from scratch. Next.js keeps earlier pages in memory, so we use this at login
 * and logout: one user must never see what another user had open.
 */
export function openFresh(path: "/login" | "/pets") {
  window.location.replace(path);
}
