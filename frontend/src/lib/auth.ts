import { ApiError, request } from "./api";

export type User = { name: string; email: string };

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
