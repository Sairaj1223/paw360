// Every request to the backend goes through this file.

export class ApiError extends Error {
  constructor(
    message: string,
    public status: number,
  ) {
    super(message);
  }
}

function readCsrfToken() {
  return document.cookie.match(/(?:^|; )XSRF-TOKEN=([^;]*)/)?.[1];
}

// The backend gives us a token, and we must send it back with every change.
// Other websites cannot read it, so they cannot act as our user.
async function getCsrfToken() {
  if (!readCsrfToken()) await fetch("/api/auth/me");
  return decodeURIComponent(readCsrfToken() ?? "");
}

export async function request(
  path: string,
  method: "GET" | "POST" | "PUT" | "DELETE" = "GET",
  body?: object | URLSearchParams | FormData,
): Promise<Response> {
  const headers: Record<string, string> = {};
  if (method !== "GET") headers["X-XSRF-TOKEN"] = await getCsrfToken();
  // The browser sets the right content type for forms by itself.
  const isForm = body instanceof URLSearchParams || body instanceof FormData;
  if (body && !isForm) headers["Content-Type"] = "application/json";

  const response = await fetch(`/api${path}`, {
    method,
    headers,
    body: isForm ? body : body && JSON.stringify(body),
  });
  if (!response.ok) {
    throw new ApiError(messageFor(response.status), response.status);
  }
  return response;
}

function messageFor(status: number) {
  if (status === 400) return "Some details are not valid. Please check the form.";
  if (status === 401) return "Please log in again.";
  if (status === 403) return "Your page is out of date. Please refresh and try again.";
  if (status === 404) return "This no longer exists. Please refresh the page.";
  if (status === 410) return "This link has expired or was already used.";
  if (status === 413) return "This file is too big.";
  if (status === 415) return "Only PDF, JPG and PNG files are allowed.";
  if (status === 429) return "Too many wrong passwords. Wait 15 minutes, or reset your password.";
  return "Could not reach the server. Is the backend running?";
}

export function isLoggedOut(error: unknown) {
  return error instanceof ApiError && error.status === 401;
}

export function errorMessage(error: unknown): string {
  // fetch throws a TypeError when it cannot connect at all.
  if (error instanceof TypeError) return "Could not connect. Please try again.";
  return error instanceof Error ? error.message : "Something went wrong.";
}
