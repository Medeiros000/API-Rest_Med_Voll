import {
  ArrowUpRight,
  CalendarCheck2,
  CalendarDays,
  Clock3,
  Stethoscope,
  UsersRound,
} from "lucide-react";
import { Link } from "react-router-dom";
import AppointmentTable from "../components/AppointmentTable";
import DemoDataPanel from "../components/DemoDataPanel";
import OperationsPanel from "../components/OperationsPanel";
import { ErrorState, LoadingState } from "../components/PageFeedback";
import StatCard from "../components/StatCard";
import { useClinicData } from "../data/ClinicDataContext";

function localIsoDate() {
  const now = new Date();
  const offset = now.getTimezoneOffset() * 60_000;
  return new Date(now.getTime() - offset).toISOString().slice(0, 10);
}

export default function DashboardPage() {
  const { doctors, patients, appointments, loading, error, refresh } = useClinicData();
  const weekday = new Intl.DateTimeFormat("pt-BR", { weekday: "long" })
    .format(new Date())
    .toLocaleUpperCase("pt-BR");
  const dateLabel = new Intl.DateTimeFormat("pt-BR", { day: "2-digit", month: "long" })
    .format(new Date())
    .toLocaleUpperCase("pt-BR");
  const today = localIsoDate();
  const todayAppointments = appointments.filter((item) => item.data === today);
  const waiting = appointments.filter((item) => item.andamento === "Agendada");
  const upcoming = appointments
    .filter((item) => item.data >= today && item.andamento !== "Cancelada")
    .sort((a, b) => `${a.data} ${a.hora}`.localeCompare(`${b.data} ${b.hora}`))
    .slice(0, 5);

  return (
    <div className="page-stack">
      <OperationsPanel doctors={doctors} />

      <div className="welcome-row">
        <div>
          <p className="eyebrow">{weekday}, {dateLabel}</p>
          <h2>Olá, Marina <span aria-hidden="true">✦</span></h2>
          <p className="welcome-subtitle">Acompanhe o cuidado e a rotina da sua clínica hoje.</p>
        </div>
        <Link className="button button--primary" to="/consultas">
          <CalendarDays size={17} /> Ver agenda
        </Link>
      </div>

      {error && <ErrorState message={error} onRetry={() => void refresh()} />}
      {loading && appointments.length === 0 ? (
        <LoadingState />
      ) : (
        <>
          <section className="stats-grid" aria-label="Indicadores da clínica">
            <StatCard
              label="Pacientes ativos"
              value={patients.length}
              helper="Cadastros na clínica"
              icon={UsersRound}
              tone="teal"
            />
            <StatCard
              label="Profissionais"
              value={doctors.length}
              helper="Equipe assistencial"
              icon={Stethoscope}
              tone="blue"
            />
            <StatCard
              label="Consultas hoje"
              value={todayAppointments.length}
              helper="Na agenda de hoje"
              icon={CalendarCheck2}
              tone="green"
            />
            <StatCard
              label="Aguardando atendimento"
              value={waiting.length}
              helper="Consultas agendadas"
              icon={Clock3}
              tone="amber"
            />
          </section>

          <section className="content-card">
            <div className="section-heading">
              <div>
                <div className="eyebrow">ROTINA CLÍNICA</div>
                <h2>Próximos agendamentos</h2>
                <p>Uma visão rápida dos atendimentos programados.</p>
              </div>
              <Link className="subtle-link" to="/consultas">
                Agenda completa <ArrowUpRight size={15} />
              </Link>
            </div>
            <AppointmentTable appointments={upcoming} compact />
          </section>

          <DemoDataPanel compact />
        </>
      )}
    </div>
  );
}
