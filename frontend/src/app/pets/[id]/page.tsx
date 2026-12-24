import { Suspense } from "react";
import PetDetails from "@/components/PetDetails";

export default function PetPage() {
  return (
    <Suspense fallback={<p role="status" className="p-8 text-stone-600">Loading...</p>}>
      <PetDetails />
    </Suspense>
  );
}
