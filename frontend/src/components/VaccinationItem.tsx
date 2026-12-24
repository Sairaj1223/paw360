import RecordCard from "@/components/RecordCard";
import { formatDate } from "@/lib/dates";
import { STATUS } from "@/lib/vaccinations";
import type { Vaccination } from "@/lib/vaccinations";

type Props = {
  vaccination: Vaccination;
  onGiven: () => void;
  onEdit: () => void;
  onDelete: () => Promise<void>;
};

export default function VaccinationItem({ vaccination, onGiven, onEdit, onDelete }: Props) {
  const { vaccineName, givenOn, nextDueOn, notes, status } = vaccination;
  const dates = [givenOn && `Given ${formatDate(givenOn)}`, nextDueOn && `Next due ${formatDate(nextDueOn)}`];

  return (
    <RecordCard
      title={vaccineName}
      badge={STATUS[status]}
      lines={[dates.filter(Boolean).join(" · "), notes]}
      mainAction={nextDueOn ? { label: "Mark as given", description: `Mark ${vaccineName} as given`, onClick: onGiven } : undefined}
      onEdit={onEdit}
      onDelete={onDelete}
    />
  );
}
