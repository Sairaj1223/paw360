import { ApiError, request } from "./api";

export type ChatMessage = { id: number; fromUser: boolean; text: string; urgent: boolean };
export type Chat = { messages: ChatMessage[]; questionsLeft: number };

export async function getChat(petId: number): Promise<Chat> {
  return (await request(`/pets/${petId}/assistant`)).json();
}

export async function askAssistant(petId: number, question: string): Promise<Chat> {
  try {
    return await (await request(`/pets/${petId}/assistant`, "POST", { question })).json();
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
