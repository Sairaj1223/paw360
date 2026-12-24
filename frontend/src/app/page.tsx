import Link from "next/link";

export default function Home() {
  return (
    <main className="flex flex-1 flex-col items-center justify-center gap-5 px-6 py-16 text-center">
      <span className="text-6xl" aria-hidden="true">🐾</span>
      <h1 className="text-4xl font-bold tracking-tight">Paw360</h1>
      <p className="max-w-sm text-lg text-stone-600">
        Keep all your pet&apos;s care in one place.
      </p>
      <Link
        href="/pets"
        className="rounded-full bg-emerald-700 px-7 py-3 font-semibold text-white transition-colors hover:bg-emerald-800"
      >
        Go to My Pets
      </Link>
    </main>
  );
}
