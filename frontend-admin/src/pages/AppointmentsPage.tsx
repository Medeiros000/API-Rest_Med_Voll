import { CalendarDays, Search } from "lucide-react";
import { useMemo, useState } from "react";
import AppointmentTable from "../components/AppointmentTable";
import { ErrorState, LoadingState } from "../components/PageFeedback";
import { useClinicData } from "../data/ClinicDataContext";
import type { AppointmentStatus } from "../types";

const filters: { value: "Todas" | AppointmentStatus; label: string }[] = [
  { value: "Todas", label: "Todos os status" },
  { value: "Agendada", label: "Agendadas" },
  { value: "Realizada", label: "Realizadas" },
  { value: "Remarcada", label: "Remarcadas" },
  { value: "Cancelada", label: "Canceladas" },
];

export default function AppointmentsPage() {
  const { appointments, loading, error, refresh } = useClinicData();
  const [search, setSearch] = useState("");
  const [status, setStatus] = useState<(typeof filters)[number]["value"]>("Todas");
  const filteredAppointments = useMemo(() => {
    const term = search.trim().toLocaleLowerCase("pt-BR");
    return appointments
      .filter((appointment) => status === "Todas" || appointment.andamento === status)
      .filter((appointment) =>
        !term ||
        [appointment.nomePaciente, appointment.nomeMedico, appointment.especialidade]
          .join(" ")
          .toLocaleLowerCase("pt-BR")
          .includes(term),
      )
      .sort((a, b) => `${a.data} ${a.hora}`.localeCompare(`${b.data} ${b.hora}`));
  }, [appointments, search, status]);

  return (
    <div className="page-stack">
      <div className="page-intro-row">
        <div>
          <p className="eyebrow">AGENDA ASSISTENCIAL</p>
          <h2>Agendamentos</h2>
          <p className="welcome-subtitle">Acompanhe horários, pacientes e evolução dos atendimentos.</p>
        </div>
        <div className="record-count"><CalendarDays size={17} /> {appointments.length} consultas</div>
      </div>

      {error && <ErrorState message={error} onRetry={() => void refresh()} />}
      {loading && appointments.length === 0 ? (
        <LoadingState label="Carregando agendamentos..." />
      ) : (
        <section className="content-card">
          <div className="table-toolbar">
            <div>
              <h3>Consultas e atendimentos</h3>
              <p>Registros clínicos fictícios são identificados como demonstração.</p>
            </div>
            <div className="table-filters">
              <label className="search-field">
                <Search size={17} aria-hidden="true" />
                <input
                  type="search"
                  placeholder="Paciente ou profissional"
                  value={search}
                  onChange={(event) => setSearch(event.target.value)}
                  aria-label="Buscar por paciente, profissional ou especialidade"
                />
              </label>
              <label className="select-field">
                <span className="sr-only">Filtrar por status</span>
                <select value={status} onChange={(event) => setStatus(event.target.value as typeof status)}>
                  {filters.map((filter) => <option key={filter.value} value={filter.value}>{filter.label}</option>)}
                </select>
              </label>
            </div>
          </div>
          <AppointmentTable appointments={filteredAppointments} />
          <div className="table-bottom-note">
            Exibindo {filteredAppointments.length} de {appointments.length} consultas
          </div>
        </section>
      )}
    </div>
  );
}
