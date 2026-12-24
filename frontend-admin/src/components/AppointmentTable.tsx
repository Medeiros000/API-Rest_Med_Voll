import { ArrowUpRight, CalendarClock } from "lucide-react";
import { Link } from "react-router-dom";
import type { Appointment } from "../types";
import StatusBadge from "./StatusBadge";

export function formatDate(value: string) {
  const date = new Date(`${value}T12:00:00`);
  return Number.isNaN(date.getTime())
    ? value
    : new Intl.DateTimeFormat("pt-BR", { day: "2-digit", month: "short" }).format(date);
}

export default function AppointmentTable({
  appointments,
  compact = false,
}: {
  appointments: Appointment[];
  compact?: boolean;
}) {
  if (appointments.length === 0) {
    return (
      <div className="empty-state">
        <CalendarClock size={23} />
        <strong>Nenhum agendamento encontrado</strong>
        <span>Os agendamentos aparecerão aqui quando estiverem disponíveis.</span>
      </div>
    );
  }

  return (
    <div className="table-scroll">
      <table className="data-table appointments-table">
        <thead>
          <tr>
            <th>Data e hora</th>
            <th>Paciente</th>
            <th>Profissional</th>
            <th>Status</th>
            {!compact && <th>Registro clínico</th>}
          </tr>
        </thead>
        <tbody>
          {appointments.map((appointment) => (
            <tr key={appointment.id}>
              <td>
                <div className="cell-primary">{formatDate(appointment.data)}</div>
                <div className="cell-secondary">{appointment.hora}</div>
              </td>
              <td>
                <div className="cell-primary">{appointment.nomePaciente}</div>
                <div className="cell-secondary">{appointment.tipoPaciente}</div>
              </td>
              <td>
                <div className="cell-primary">{appointment.nomeMedico}</div>
                <div className="cell-secondary">{appointment.especialidade}</div>
              </td>
              <td>
                <div className="badge-stack">
                  <StatusBadge status={appointment.andamento} />
                  {appointment.demonstracao && <span className="demo-tag">Demo</span>}
                </div>
              </td>
              {!compact && (
                <td className="clinical-note">
                  {appointment.observacoes || "Sem observações"}
                </td>
              )}
            </tr>
          ))}
        </tbody>
      </table>
      {compact && (
        <Link className="table-footer-link" to="/consultas">
          Ver todos os agendamentos <ArrowUpRight size={15} />
        </Link>
      )}
    </div>
  );
}
