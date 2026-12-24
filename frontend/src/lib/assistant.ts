import { ApiError, request } from "./api";

export type ChatMessage = { id: number; fromUser: boolean; text: string; urgent: boolean; hasPhoto: boolean };
export type Chat = { messages: ChatMessage[]; questionsLeft: number };

export async function getChat(petId: number): Promise<Chat> {
  return (await request(`/pets/${petId}/assistant`)).json();
}

/** The photo is a data URL from preparePhoto, or null. */
export async function askAssistant(petId: number, question: string, photo: string | null): Promise<Chat> {
  const base64 = photo?.split(",")[1] ?? null;
  try {
    return await (await request(`/pets/${petId}/assistant`, "POST", { question, photo: base64 })).json();
  } catch (error) {
    if (error instanceof ApiError && error.status === 429) {
      throw new Error("You have no questions left today. Please come back tomorrow.");
    }
    if (error instanceof ApiError && error.status === 503) {
      throw new Error("The assistant is busy. Please try again later. This question wasn't counted.");
    }
    throw error;
  }
}

export async function clearChat(petId: number): Promise<void> {
  await request(`/pets/${petId}/assistant`, "DELETE");
}
