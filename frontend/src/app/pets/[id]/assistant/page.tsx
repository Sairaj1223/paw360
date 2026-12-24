import { Suspense } from "react";
import AssistantChat from "@/components/AssistantChat";

export default function AssistantPage() {
  return (
    <Suspense fallback={<p role="status" className="p-8 text-stone-600">Loading...</p>}>
      <AssistantChat />
    </Suspense>
  );
}
