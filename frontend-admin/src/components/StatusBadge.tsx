import { CircleCheck, Clock3, RotateCcw, XCircle } from "lucide-react";
import type { AppointmentStatus } from "../types";

const statusDetails: Record<
  AppointmentStatus,
  { label: string; className: string; icon: typeof CircleCheck }
> = {
  Agendada: { label: "Agendada", className: "status--scheduled", icon: Clock3 },
  Realizada: { label: "Realizada", className: "status--complete", icon: CircleCheck },
  Cancelada: { label: "Cancelada", className: "status--cancelled", icon: XCircle },
  Remarcada: { label: "Remarcada", className: "status--rescheduled", icon: RotateCcw },
};

export default function StatusBadge({ status }: { status: AppointmentStatus }) {
  const detail = statusDetails[status] ?? statusDetails.Agendada;
  const Icon = detail.icon;
  return (
    <span className={`status-badge ${detail.className}`}>
      <Icon size={14} aria-hidden="true" />
      {detail.label}
    </span>
  );
}
