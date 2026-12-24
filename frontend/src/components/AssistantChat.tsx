"use client";

import Link from "next/link";
import { useParams } from "next/navigation";
import { useCallback, useEffect, useRef, useState } from "react";
import { errorMessage, isLoggedOut } from "@/lib/api";
import { askAssistant, clearChat, getChat } from "@/lib/assistant";
import type { Chat, ChatMessage } from "@/lib/assistant";
import { openFresh } from "@/lib/auth";
import { getPet } from "@/lib/pets";
import { preparePhoto } from "@/lib/photo";
import type { Pet } from "@/lib/pets";
import { clinicsNearMe } from "@/lib/vaccinations";

const suggestions = [
  "What should I ask my vet at the next visit?",
  "How often should I bathe my pet?",
  "Which foods are unsafe for my pet?",
];

const photoQuestion = "What do you notice in this photo?"; // used if the user types nothing

function Message({ message }: { message: ChatMessage }) {
  if (message.fromUser) {
    return (
      <li className="ml-auto max-w-[85%] rounded-3xl rounded-br-lg bg-emerald-700 px-4 py-3 text-white">
        <span className="sr-only">You: </span>
        {message.hasPhoto && <p className="mb-1 text-sm font-semibold">📷 Photo sent</p>}
        <p className="whitespace-pre-wrap break-words">{message.text}</p>
      </li>
    );
  }
  return (
    <li className="mr-auto max-w-[85%] rounded-3xl rounded-bl-lg border border-stone-200 bg-white px-4 py-3">
      <span className="sr-only">Assistant: </span>
      {message.urgent && (
        <div className="mb-3 rounded-2xl bg-red-100 p-3 text-red-900">
          <p className="font-bold">Contact a vet now</p>
          <a href={clinicsNearMe} target="_blank" rel="noopener noreferrer" className="font-semibold underline">Find vets near me</a>
        </div>
      )}
      <p className="whitespace-pre-wrap break-words">{message.text}</p>
    </li>
  );
}

export default function AssistantChat() {
  const petId = Number(useParams<{ id: string }>().id);
  const [pet, setPet] = useState<Pet | null>(null);
  const [chat, setChat] = useState<Chat | null>(null);
  const [question, setQuestion] = useState("");
  const [photo, setPhoto] = useState<string | null>(null);
  const [waitingFor, setWaitingFor] = useState<string | null>(null); // the question being answered
  const [confirming, setConfirming] = useState(false);
  const [error, setError] = useState("");
  const end = useRef<HTMLDivElement>(null);
  const photoInput = useRef<HTMLInputElement>(null);

  const showProblem = useCallback((problem: unknown) => {
    if (isLoggedOut(problem)) openFresh("/login");
    else setError(errorMessage(problem));
  }, []);

  useEffect(() => {
    Promise.all([getPet(petId), getChat(petId)]).then(([thePet, theChat]) => {
      setPet(thePet);
      setChat(theChat);
      setError("");
    }, showProblem);
  }, [petId, showProblem]);

  useEffect(() => {
    end.current?.scrollIntoView({ block: "end" });
  }, [chat, waitingFor]);

  async function choosePhoto(file: File | undefined) {
    if (!file) return;
    setError("");
    try {
      setPhoto(await preparePhoto(file));
    } catch (problem) {
      setError(errorMessage(problem));
    }
  }

  async function ask(typed: string) {
    const text = typed.trim() || (photo ? photoQuestion : "");
    if (!text || waitingFor !== null) return;
    setWaitingFor(text);
    setQuestion("");
    setError("");
    try {
      setChat(await askAssistant(petId, text, photo));
      setPhoto(null);
    } catch (problem) {
      setQuestion(typed); // Nobody should have to type it again.
      showProblem(problem);
    }
    setWaitingFor(null);
  }

  async function handleClear() {
    try {
      await clearChat(petId);
      setChat(await getChat(petId));
    } catch (problem) {
      showProblem(problem);
    }
    setConfirming(false);
  }

  const noneLeft = chat?.questionsLeft === 0;

  return (
    <main className="mx-auto flex w-full max-w-2xl flex-1 flex-col px-5 pt-8">
      <Link href={`/pets/${petId}`} className="font-semibold text-emerald-800 hover:underline">← {pet?.name ?? "Back"}</Link>
      <h1 className="mt-4 text-3xl font-bold tracking-tight">AI assistant</h1>
      <p className="mt-2 text-stone-700">
        General pet care help{pet && ` for ${pet.name}`}. It isn&apos;t a vet, can be wrong, and can&apos;t diagnose from a photo.
      </p>
      <p className="mt-3 rounded-2xl bg-red-50 p-3 text-sm text-red-900">
        In an emergency, don&apos;t wait for an answer.{" "}
        <a href={clinicsNearMe} target="_blank" rel="noopener noreferrer" className="font-semibold underline">Find vets near me</a>
      </p>

      {!chat && !error && <p role="status" className="mt-6 text-stone-600">Loading...</p>}

      {chat?.messages.length === 0 && waitingFor === null && (
        <div className="mt-6 flex flex-col items-start gap-2">
          <p className="font-semibold">Try asking:</p>
          {suggestions.map((text) => (
            <button key={text} onClick={() => ask(text)} disabled={noneLeft} className="rounded-2xl bg-violet-100 px-4 py-2.5 text-left hover:bg-violet-200 disabled:opacity-60">
              {text}
            </button>
          ))}
        </div>
      )}

      <ul aria-live="polite" aria-label="Chat" className="mt-6 flex flex-col gap-3">
        {chat?.messages.map((message) => <Message key={message.id} message={message} />)}
        {waitingFor !== null && (
          <>
            <Message message={{ id: 0, fromUser: true, text: waitingFor, urgent: false, hasPhoto: photo !== null }} />
            <li className="mr-auto px-2 text-stone-600">Thinking...</li>
          </>
        )}
      </ul>
      <div ref={end} className="scroll-mb-64" />

      {chat && (
        <div className="sticky bottom-0 mt-auto bg-background pb-5 pt-4">
          {error && <p role="alert" className="mb-3 text-red-700">{error}</p>}
          {photo && waitingFor === null && (
            <div className="mb-3 flex items-center gap-3">
              {/* eslint-disable-next-line @next/next/no-img-element -- a local preview, not a file on the website */}
              <img src={photo} alt="The photo you chose" className="size-20 rounded-2xl object-cover" />
              <button onClick={() => setPhoto(null)} className="font-semibold text-red-700 underline">Remove photo</button>
            </div>
          )}
          <form
            onSubmit={(event) => {
              event.preventDefault();
              ask(question);
            }}
            className="flex items-end gap-2"
          >
            <textarea
              aria-label="Your question"
              rows={2}
              maxLength={1000}
              value={question}
              onChange={(event) => setQuestion(event.target.value)}
              onKeyDown={(event) => {
                if (event.key === "Enter" && !event.shiftKey && !event.nativeEvent.isComposing) {
                  event.preventDefault();
                  ask(question);
                }
              }}
              placeholder="Ask about food, grooming, behaviour..."
              className="min-w-0 flex-1 resize-none rounded-2xl border border-stone-300 bg-white px-3 py-2.5 outline-none focus:border-emerald-600 focus:ring-2 focus:ring-emerald-200"
            />
            <input
              ref={photoInput}
              type="file"
              accept="image/*"
              aria-label="Choose a photo"
              className="hidden"
              onChange={(event) => {
                choosePhoto(event.target.files?.[0]);
                event.target.value = ""; // So the same photo can be chosen again.
              }}
            />
            <button type="button" onClick={() => photoInput.current?.click()} disabled={waitingFor !== null} aria-label="Add a photo" className="rounded-full bg-violet-100 px-4 py-3 hover:bg-violet-200 disabled:opacity-60">
              📷
            </button>
            <button disabled={waitingFor !== null} className="rounded-full bg-emerald-700 px-5 py-3 font-semibold text-white hover:bg-emerald-800 disabled:opacity-60">
              Ask
            </button>
          </form>
          <p className="mt-2 text-sm text-stone-600">
            {chat.questionsLeft} question{chat.questionsLeft === 1 ? "" : "s"} left today. Your question, any photo, and your pet&apos;s breed, age, weight,
            medicines and vaccines are sent to Google Gemini. Don&apos;t include people or personal details. Paw360 doesn&apos;t keep the photo.
          </p>
          {chat.messages.length > 0 &&
            (confirming ? (
              <p className="mt-2 flex flex-wrap gap-4 text-sm">
                Delete this chat?
                <button onClick={handleClear} className="font-semibold text-red-700 underline">Yes, delete</button>
                <button onClick={() => setConfirming(false)} className="font-semibold underline">Keep</button>
              </p>
            ) : (
              <button onClick={() => setConfirming(true)} className="mt-2 text-sm font-semibold text-stone-700 underline">Clear chat</button>
            ))}
        </div>
      )}
      {!chat && error && <p role="alert" className="mt-6 rounded-2xl bg-red-50 p-4 text-red-800">{error}</p>}
    </main>
  );
}
