import { Activity, CalendarClock, Check, Clock3, RefreshCw, ShieldAlert, UsersRound } from "lucide-react";
import { useCallback, useEffect, useState } from "react";
import { clinicApi } from "../api";
import type { Doctor, OperationalAppointment, OperationalDashboard } from "../types";

const priorityReasons = [
  "Prioridade clínica",
  "Preferência legal",
  "Retorno / continuidade do cuidado",
  "Adiantamento de horário",
  "Ajuste operacional",
  "Outro",
] as const;

function localDate() {
  const now = new Date();
  return new Date(now.getTime() - now.getTimezoneOffset() * 60_000).toISOString().slice(0, 10);
}

function statusLabel(status: string) {
  const labels: Record<string, string> = {
    Agendada: "Agendada",
    EmAtendimento: "Em atendimento",
    AguardandoRetorno: "Aguardando retorno",
    Realizada: "Concluída",
    Cancelada: "Cancelada",
    Remarcada: "Remarcada",
  };
  return labels[status] ?? status;
}

export default function OperationsPanel({ doctors }: { doctors: Doctor[] }) {
  const [date, setDate] = useState(localDate);
  const [doctorId, setDoctorId] = useState("");
  const [status, setStatus] = useState("");
  const [priorityOnly, setPriorityOnly] = useState(false);
  const [dashboard, setDashboard] = useState<OperationalDashboard | null>(null);
  const [appointments, setAppointments] = useState<OperationalAppointment[]>([]);
  const [reasonSelections, setReasonSelections] = useState<Record<number, string>>({});
  const [otherReasons, setOtherReasons] = useState<Record<number, string>>({});
  const [error, setError] = useState<string | null>(null);
  const [busyId, setBusyId] = useState<number | null>(null);

  const refresh = useCallback(async () => {
    setError(null);
    try {
      const filters = {
        data: date,
        ...(doctorId ? { medicoId: Number(doctorId) } : {}),
        ...(status ? { andamento: status } : {}),
        ...(priorityOnly ? { prioritario: true } : {}),
      };
      const [nextDashboard, nextAppointments] = await Promise.all([
        clinicApi.operationalDashboard(date),
        clinicApi.operationalAppointments(filters),
      ]);
      setDashboard(nextDashboard);
      setAppointments(nextAppointments);
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : "Não foi possível carregar o painel operacional.");
    }
  }, [date, doctorId, status, priorityOnly]);

  useEffect(() => { void refresh(); }, [refresh]);

  const orderedAppointments = [...appointments].sort((first, second) =>
    Number(second.prioritario) - Number(first.prioritario)
    || first.hora.localeCompare(second.hora)
    || first.id - second.id,
  );
  const queuePositions = new Map(
    orderedAppointments
      .filter((appointment) => appointment.andamento !== "Realizada" && appointment.andamento !== "Cancelada")
      .map((appointment, index) => [appointment.id, index + 1]),
  );

  function selectedReason(appointment: OperationalAppointment) {
    const storedReason = appointment.motivoPrioridade ?? "";
    return reasonSelections[appointment.id]
      ?? (priorityReasons.includes(storedReason as (typeof priorityReasons)[number]) ? storedReason : storedReason ? "Outro" : "");
  }

  function storedOtherReason(appointment: OperationalAppointment) {
    const storedReason = appointment.motivoPrioridade ?? "";
    return priorityReasons.includes(storedReason as (typeof priorityReasons)[number]) ? "" : storedReason;
  }

  function reasonFor(appointment: OperationalAppointment) {
    const selection = selectedReason(appointment);
    return selection === "Outro"
      ? (otherReasons[appointment.id] ?? appointment.motivoPrioridade ?? "").trim()
      : selection;
  }

  async function togglePriority(appointment: OperationalAppointment) {
    const motivo = appointment.prioritario ? "" : reasonFor(appointment);
    if (!appointment.prioritario && !motivo) {
      setError("Informe o motivo antes de priorizar a consulta.");
      return;
    }
    setBusyId(appointment.id);
    try {
      await clinicApi.setAppointmentPriority(appointment.id, !appointment.prioritario, motivo ?? "");
      await refresh();
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : "Não foi possível atualizar a prioridade.");
    } finally {
      setBusyId(null);
    }
  }

  async function reassign(appointment: OperationalAppointment, nextDoctor: string) {
    if (!nextDoctor) return;
    const motivo = reasonFor(appointment);
    if (!motivo) {
      setError("Informe o motivo do encaminhamento antes de salvar.");
      return;
    }
    setBusyId(appointment.id);
    try {
      await clinicApi.reassignAppointment(appointment.id, Number(nextDoctor), motivo);
      setReasonSelections((current) => ({ ...current, [appointment.id]: "" }));
      setOtherReasons((current) => ({ ...current, [appointment.id]: "" }));
      await refresh();
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : "Não foi possível encaminhar a consulta.");
    } finally {
      setBusyId(null);
    }
  }

  return (
    <section className="content-card operations-panel">
      <div className="section-heading">
        <div><p className="eyebrow">OPERAÇÃO DA CLÍNICA</p><h2>Painel do dia</h2><p>Fila, turnos e encaminhamentos operacionais.</p></div>
        <button className="button button--secondary" type="button" onClick={() => void refresh()}><RefreshCw size={15} /> Atualizar</button>
      </div>
      {dashboard && <div className="operations-metrics">
        <span><CalendarClock size={16} /> {dashboard.consultas} consultas</span>
        <span><Clock3 size={16} /> {dashboard.agendadas} aguardando</span>
        <span><Activity size={16} /> {dashboard.emAtendimento} em atendimento</span>
        <span><ShieldAlert size={16} /> {dashboard.aguardandoRetorno} retornos</span>
        <span><Check size={16} /> {dashboard.concluidas} concluídas</span>
        <span><UsersRound size={16} /> {dashboard.medicosEmTurno}/{dashboard.medicosAtivos} médicos em turno</span>
        <span>{dashboard.prioritarias} prioritárias</span>
      </div>}
      <p className="queue-guidance">Ordem da fila: prioridade primeiro e, em seguida, horário. Retornos são listados na data prevista.</p>
      <div className="operations-filters">
        <label>Data<input type="date" value={date} onChange={(event) => setDate(event.target.value)} /></label>
        <label>Médico<select value={doctorId} onChange={(event) => setDoctorId(event.target.value)}><option value="">Todos os médicos</option>{doctors.map((doctor) => <option value={doctor.id} key={doctor.id}>{doctor.nome}</option>)}</select></label>
        <label>Status<select value={status} onChange={(event) => setStatus(event.target.value)}><option value="">Todos</option><option value="Agendada">Agendada</option><option value="EmAtendimento">Em atendimento</option><option value="AguardandoRetorno">Aguardando retorno</option><option value="Realizada">Concluída</option><option value="Cancelada">Cancelada</option></select></label>
        <label className="priority-filter"><input type="checkbox" checked={priorityOnly} onChange={(event) => setPriorityOnly(event.target.checked)} /> Prioritárias</label>
      </div>
      {error && <p className="error-message" role="alert">{error}</p>}
      <div className="table-scroll">
        <table className="data-table">
          <thead><tr><th>Fila</th><th>Horário</th><th>Paciente</th><th>Médico</th><th>Status</th><th>Prioridade / encaminhamento</th></tr></thead>
          <tbody>{orderedAppointments.map((appointment) => <tr key={appointment.id} className={appointment.prioritario ? "appointment-row--priority" : undefined}>
            <td>{queuePositions.has(appointment.id) ? <span className="queue-position">#{queuePositions.get(appointment.id)}</span> : "—"}</td>
            <td>{appointment.hora}</td>
            <td>{appointment.nomePaciente}</td>
            <td>{appointment.nomeMedico}</td>
            <td><span className={`operations-status operations-status--${appointment.andamento.toLowerCase()}`}>{statusLabel(appointment.andamento)}</span></td>
            <td>
              {appointment.andamento !== "Realizada" && appointment.andamento !== "Cancelada" ? <>
              <div className="priority-reason">
                <span className={`priority-indicator${appointment.prioritario ? " priority-indicator--active" : ""}`}>
                  {appointment.prioritario ? "Prioritária" : "Sem prioridade"}
                </span>
                <label className="sr-only" htmlFor={`reason-${appointment.id}`}>Motivo da prioridade ou encaminhamento</label>
                <select id={`reason-${appointment.id}`} value={selectedReason(appointment)} onChange={(event) => setReasonSelections((current) => ({ ...current, [appointment.id]: event.target.value }))}>
                  <option value="">Selecione o motivo</option>
                  {priorityReasons.map((reason) => <option key={reason} value={reason}>{reason}</option>)}
                </select>
                {selectedReason(appointment) === "Outro" && <input aria-label="Descreva outro motivo" placeholder="Descreva o motivo" maxLength={500} value={otherReasons[appointment.id] ?? storedOtherReason(appointment)} onChange={(event) => setOtherReasons((current) => ({ ...current, [appointment.id]: event.target.value }))} />}
              </div>
              <div className="operations-actions">
                <button className="button button--secondary" type="button" disabled={busyId === appointment.id || (!appointment.prioritario && !reasonFor(appointment))} onClick={() => void togglePriority(appointment)}>{appointment.prioritario ? "Retirar prioridade" : "Priorizar"}</button>
                <select aria-label={`Encaminhar paciente ${appointment.nomePaciente}`} value="" disabled={busyId === appointment.id} onChange={(event) => void reassign(appointment, event.target.value)}>
                  <option value="">Encaminhar para…</option>{doctors.filter((doctor) => doctor.id !== appointment.medicoId).map((doctor) => <option key={doctor.id} value={doctor.id}>{doctor.nome}</option>)}
                </select>
              </div>
              </> : <span>Consulta encerrada</span>}
            </td>
          </tr>)}</tbody>
        </table>
        {appointments.length === 0 && <p className="empty-state">Nenhuma consulta corresponde aos filtros selecionados.</p>}
      </div>
    </section>
  );
}
