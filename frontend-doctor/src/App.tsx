import {
  Activity, CalendarDays, Check, Clock3, HeartPulse, LoaderCircle, LogOut,
  Moon, Save, ShieldCheck, Stethoscope, Sun, UserRound, RotateCcw, FileText,
} from "lucide-react";
import { useCallback, useEffect, useState, type FormEvent } from "react";
import { doctorApi, type Appointment, type AuthSession, type ClinicalDocument, type DoctorShift } from "./api";
import { useTheme } from "./theme";

function todayString() {
  const now = new Date();
  return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, "0")}-${String(now.getDate()).padStart(2, "0")}`;
}

function ThemeButton() {
  const { theme, toggle } = useTheme();
  return <button className="icon-button" type="button" onClick={toggle} aria-label={`Ativar tema ${theme === "dark" ? "claro" : "escuro"}`}>{theme === "dark" ? <Sun size={18} /> : <Moon size={18} />}</button>;
}

function Brand() {
  return <div className="brand"><span className="brand-mark"><HeartPulse size={22} strokeWidth={2.2} /></span><span><strong>voll<span>.med</span></strong><small>PORTAL MÉDICO</small></span></div>;
}

function LoginPage({ onLogin }: { onLogin: (login: string, password: string) => Promise<void> }) {
  const [login, setLogin] = useState("");
  const [password, setPassword] = useState("");
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<string | null>(null);

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setBusy(true); setError(null);
    try { await onLogin(login, password); }
    catch (reason) { setError(reason instanceof Error ? reason.message : "Não foi possível entrar."); }
    finally { setBusy(false); }
  }

  return <main className="auth-page"><section className="auth-card">
    <div className="auth-top"><Brand /><ThemeButton /></div>
    <p className="eyebrow">ACESSO PROFISSIONAL</p>
    <h1>Entre na sua agenda</h1>
    <p className="muted">Acesse com o e-mail vinculado ao seu cadastro médico.</p>
    <form className="login-form" onSubmit={(event) => void submit(event)}>
      <label>E-mail profissional<input required type="email" autoComplete="username" value={login} onChange={(event) => setLogin(event.target.value)} /></label>
      <label>Senha<input required type="password" autoComplete="current-password" value={password} onChange={(event) => setPassword(event.target.value)} /></label>
      {error && <p className="error-message" role="alert">{error}</p>}
      <button className="primary-button" disabled={busy}>{busy ? <LoaderCircle className="spin" size={17} /> : <Stethoscope size={17} />} Acessar Portal Médico</button>
    </form>
    <div className="privacy-note"><ShieldCheck size={17} /><span>Agenda individual: somente consultas vinculadas ao seu perfil são exibidas.</span></div>
  </section></main>;
}

function AppointmentCard({
  appointment,
  agendaDate,
  onUpdate,
}: {
  appointment: Appointment;
  agendaDate: string;
  onUpdate: (appointment: Appointment) => void;
}) {
  const [evolution, setEvolution] = useState("");
  const [instructions, setInstructions] = useState("");
  const [returnDate, setReturnDate] = useState(appointment.dataRetorno ?? "");
  const [showReturnDate, setShowReturnDate] = useState(false);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [priorityReason, setPriorityReason] = useState("");
  const [documents, setDocuments] = useState<ClinicalDocument[]>([]);
  const [showDocuments, setShowDocuments] = useState(false);
  const [documentType, setDocumentType] = useState("RECEITA");
  const [documentTitle, setDocumentTitle] = useState("");
  const [documentContent, setDocumentContent] = useState("");
  const canEdit = appointment.andamento === "EmAtendimento";
  const canSetPriority = appointment.andamento !== "Realizada" && appointment.andamento !== "Cancelada";
  const returnIsDue = Boolean(appointment.dataRetorno && appointment.dataRetorno <= todayString());

  async function update(status: string, dataRetorno?: string) {
    setBusy(true); setError(null);
    try {
      onUpdate(await doctorApi.update(appointment.id, status, {
        evolucao: evolution,
        orientacoesInformativas: instructions,
        ...(dataRetorno ? { dataRetorno } : {}),
      }));
      setEvolution("");
      setInstructions("");
      setShowReturnDate(false);
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : "Não foi possível atualizar o atendimento.");
    } finally {
      setBusy(false);
    }
  }

  async function togglePriority() {
    setBusy(true); setError(null);
    try {
      onUpdate(await doctorApi.setPriority(
        appointment.id,
        !appointment.prioritario,
        appointment.prioritario ? "" : priorityReason,
      ));
      setPriorityReason("");
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : "Não foi possível atualizar a prioridade.");
    } finally {
      setBusy(false);
    }
  }

  async function loadDocuments() {
    try {
      setDocuments(await doctorApi.documents(appointment.id));
      setShowDocuments(true);
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : "Não foi possível carregar os documentos.");
    }
  }

  async function createDocument(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setBusy(true); setError(null);
    try {
      await doctorApi.createDocument(appointment.id, {
        tipo: documentType,
        titulo: documentTitle,
        conteudo: documentContent,
      });
      setDocumentTitle(""); setDocumentContent("");
      setDocuments(await doctorApi.documents(appointment.id));
      setShowDocuments(true);
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : "Não foi possível emitir o documento.");
    } finally {
      setBusy(false);
    }
  }

  return <article className="appointment-card">
    <div className="appointment-time"><Clock3 size={15} /><strong>{appointment.dataRetorno === agendaDate && appointment.data !== agendaDate ? "Retorno" : appointment.hora}</strong></div>
    <div className="appointment-main">
      <div className="appointment-heading"><div><strong>{appointment.nomePaciente}</strong><span>{appointment.especialidade}</span></div><StatusBadge status={appointment.andamento} /></div>
      {appointment.observacoes && <p className="booking-note"><strong>Observação da marcação:</strong> {appointment.observacoes}</p>}
      {appointment.dataRetorno && <p className="return-note"><RotateCcw size={14} /> Retorno previsto: {new Date(`${appointment.dataRetorno}T12:00:00`).toLocaleDateString("pt-BR")}</p>}
      {appointment.dataConclusao && <p className="booking-note">Atendimento concluído em {new Date(`${appointment.dataConclusao}T12:00:00`).toLocaleDateString("pt-BR")}</p>}
      {canEdit && <>
        <label className="notes-field">Evolução clínica
          <textarea value={evolution} onChange={(event) => setEvolution(event.target.value)} maxLength={4000} rows={3} placeholder="Registre a evolução deste atendimento..." />
        </label>
        <label className="notes-field">Orientações / receita (informativa)
          <textarea value={instructions} onChange={(event) => setInstructions(event.target.value)} maxLength={4000} rows={2} placeholder="Informações para o paciente; não substitui uma prescrição formal." />
        </label>
      </>}
      {error && <p className="error-message" role="alert">{error}</p>}
      <div className="card-actions">
        {canSetPriority && <>
          {!appointment.prioritario && <input aria-label="Motivo da prioridade" maxLength={500} placeholder="Motivo da prioridade" value={priorityReason} onChange={(event) => setPriorityReason(event.target.value)} />}
          <button className="secondary-button" onClick={() => void togglePriority()} disabled={busy || (!appointment.prioritario && !priorityReason.trim())}>
            {appointment.prioritario ? "Remover prioridade" : "Priorizar"}
          </button>
        </>}
        {appointment.andamento === "Agendada" &&
          <button className="primary-button" onClick={() => void update("EmAtendimento")} disabled={busy}>{busy ? <LoaderCircle className="spin" size={15} /> : <Activity size={15} />} Iniciar atendimento</button>}
        {appointment.andamento === "AguardandoRetorno" && (returnIsDue
          ? <button className="primary-button" onClick={() => void update("EmAtendimento")} disabled={busy}>{busy ? <LoaderCircle className="spin" size={15} /> : <Activity size={15} />} Iniciar retorno</button>
          : <span className="helper-text">O retorno estará disponível na data prevista.</span>)}
        {canEdit && <>
          <button className="secondary-button" onClick={() => void update("EmAtendimento")} disabled={busy}><Save size={15} /> Salvar evolução</button>
          <button className="secondary-button" onClick={() => setShowReturnDate((current) => !current)} disabled={busy}><RotateCcw size={15} /> Aguardar retorno</button>
          <button className="primary-button" onClick={() => void update("Realizada")} disabled={busy}>{busy ? <LoaderCircle className="spin" size={15} /> : <Check size={15} />} Concluir atendimento</button>
        </>}
      </div>
      {showReturnDate && canEdit && <div className="return-form">
        <label>Data prevista para retorno<input type="date" min={todayString()} value={returnDate} onChange={(event) => setReturnDate(event.target.value)} /></label>
        <button className="primary-button" onClick={() => returnDate ? void update("AguardandoRetorno", returnDate) : setError("Selecione a data prevista para o retorno.")} disabled={busy}>Confirmar retorno</button>
      </div>}
      {appointment.evolucoes.length > 0 && <details className="clinical-history">
        <summary><FileText size={14} /> Histórico clínico ({appointment.evolucoes.length})</summary>
        {appointment.evolucoes.map((entry) => <div className="clinical-entry" key={entry.id}>
          <small>{new Date(entry.criadaEm).toLocaleString("pt-BR")}</small>
          {entry.evolucao && <p><strong>Evolução:</strong> {entry.evolucao}</p>}
          {entry.orientacoesInformativas && <p><strong>Orientações informativas:</strong> {entry.orientacoesInformativas}</p>}
          {entry.dataRetorno && <p><strong>Retorno indicado:</strong> {new Date(`${entry.dataRetorno}T12:00:00`).toLocaleDateString("pt-BR")}</p>}
        </div>)}
      </details>}
      <section className="clinical-history">
        <button className="secondary-button" type="button" onClick={() => showDocuments ? setShowDocuments(false) : void loadDocuments()}>
          <FileText size={15} /> {showDocuments ? "Ocultar documentos" : "Documentos clínicos"}
        </button>
        {showDocuments && <>
          {documents.map((document) => <div className="clinical-entry" key={document.id}>
            <strong>{document.titulo} · {document.tipo}</strong><p>{document.conteudo}</p>
            <small>{new Date(document.criadoEm).toLocaleString("pt-BR")}</small>
          </div>)}
          {(canEdit || appointment.andamento === "Realizada") && <form className="return-form" onSubmit={(event) => void createDocument(event)}>
            <label>Tipo<select value={documentType} onChange={(event) => setDocumentType(event.target.value)}>
              <option value="RECEITA">Receita</option><option value="ATESTADO">Atestado</option><option value="PEDIDO_EXAME">Pedido de exame</option><option value="RESULTADO_EXAME">Resultado de exame</option><option value="LAUDO">Laudo</option>
            </select></label>
            <label>Título<input required maxLength={160} value={documentTitle} onChange={(event) => setDocumentTitle(event.target.value)} /></label>
            <label>Conteúdo<textarea required maxLength={12000} value={documentContent} onChange={(event) => setDocumentContent(event.target.value)} /></label>
            <button className="primary-button" disabled={busy}>Emitir documento</button>
          </form>}
        </>}
      </section>
    </div>
  </article>;
}

function StatusBadge({ status }: { status: string }) {
  const labels: Record<string, string> = { Agendada: "Agendada", EmAtendimento: "Em atendimento", AguardandoRetorno: "Aguardando retorno", Realizada: "Concluída", Cancelada: "Cancelada", Remarcada: "Remarcada" };
  return <span className={`status-badge status-${status.toLowerCase()}`}>{labels[status] ?? status}</span>;
}

type AgendaFilter = "Todas" | "Agendada" | "EmAtendimento" | "AguardandoRetorno" | "Realizada";

function DoctorWorkspace({ session, onLogout }: { session: AuthSession; onLogout: () => void }) {
  const [date, setDate] = useState(todayString);
  const [filter, setFilter] = useState<AgendaFilter>("Todas");
  const [appointments, setAppointments] = useState<Appointment[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [shift, setShift] = useState<DoctorShift | null>(null);
  const [shiftError, setShiftError] = useState<string | null>(null);

  const refresh = useCallback(async () => {
    setLoading(true); setError(null);
    try { setAppointments(await doctorApi.agenda(date)); }
    catch (reason) { setError(reason instanceof Error ? reason.message : "Não foi possível carregar a agenda."); }
    finally { setLoading(false); }
  }, [date]);

  useEffect(() => { void refresh(); }, [refresh]);
  useEffect(() => {
    void doctorApi.shift().then(setShift).catch((reason: unknown) =>
      setShiftError(reason instanceof Error ? reason.message : "Não foi possível consultar o turno."),
    );
  }, []);

  async function changeShift(action: "startShift" | "endShift") {
    setShiftError(null);
    try {
      setShift(await doctorApi[action]());
    } catch (reason) {
      setShiftError(reason instanceof Error ? reason.message : "Não foi possível atualizar o turno.");
    }
  }

  function updateAppointment(updated: Appointment) {
    setAppointments((current) => current.map((item) => item.id === updated.id ? updated : item));
  }

  const waiting = appointments.filter((item) => item.andamento === "Agendada").length;
  const inProgress = appointments.filter((item) => item.andamento === "EmAtendimento").length;
  const awaitingReturn = appointments.filter((item) => item.andamento === "AguardandoRetorno").length;
  const completed = appointments.filter((item) => item.andamento === "Realizada").length;
  const visibleAppointments = filter === "Todas"
    ? appointments
    : appointments.filter((item) => item.andamento === filter);

  return <main className="workspace">
    <header className="topbar"><Brand /><div className="doctor-profile"><span><UserRound size={16} /> {session.nome}</span><ThemeButton /><button className="icon-button" onClick={onLogout} aria-label="Sair"><LogOut size={17} /></button></div></header>
    <div className="content">
      <div className="page-heading"><div><p className="eyebrow">ATENDIMENTO ASSISTENCIAL</p><h1>Minha agenda</h1><p>Consulte seus horários e registre a evolução dos atendimentos.</p></div><label className="date-filter"><CalendarDays size={17} /><span>Data</span><input type="date" value={date} onChange={(event) => setDate(event.target.value)} /></label></div>
      <section className="surface-card shift-control">
        <div><p className="eyebrow">CONTROLE DE TURNO</p><strong>{shift?.ativo ? "Turno em andamento" : "Turno encerrado"}</strong>{shift?.inicioEm && <small> Iniciado às {new Date(shift.inicioEm).toLocaleTimeString("pt-BR", { hour: "2-digit", minute: "2-digit" })}</small>}</div>
        {shift?.ativo
          ? <button className="secondary-button" onClick={() => void changeShift("endShift")}>Encerrar turno</button>
          : <button className="primary-button" onClick={() => void changeShift("startShift")}>Iniciar turno</button>}
        {shiftError && <p className="error-message" role="alert">{shiftError}</p>}
      </section>
      <section className="metrics" aria-label="Resumo da agenda"><div><span className="metric-icon metric-icon--teal"><CalendarDays size={18} /></span><small>Consultas</small><strong>{appointments.length}</strong></div><div><span className="metric-icon metric-icon--amber"><Clock3 size={18} /></span><small>Aguardando</small><strong>{waiting}</strong></div><div><span className="metric-icon metric-icon--blue"><Activity size={18} /></span><small>Em atendimento</small><strong>{inProgress}</strong></div><div><span className="metric-icon metric-icon--return"><RotateCcw size={18} /></span><small>Retornos</small><strong>{awaitingReturn}</strong></div><div><span className="metric-icon metric-icon--green"><Check size={18} /></span><small>Concluídas</small><strong>{completed}</strong></div></section>
      <section className="agenda-section">
        <div className="section-heading"><div><p className="eyebrow">AGENDA DO DIA</p><h2>{new Date(`${date}T12:00:00`).toLocaleDateString("pt-BR", { weekday: "long", day: "2-digit", month: "long", year: "numeric" })}</h2></div><span className="count-pill">{appointments.length} horários</span></div>
        {error && <div className="error-panel" role="alert">{error}<button onClick={() => void refresh()}>Tentar novamente</button></div>}
        <nav className="agenda-filters" aria-label="Filtrar consultas">
          {([
            ["Todas", `Todas (${appointments.length})`],
            ["Agendada", `Aguardando (${waiting})`],
            ["EmAtendimento", `Em atendimento (${inProgress})`],
            ["AguardandoRetorno", `Retornos (${awaitingReturn})`],
            ["Realizada", `Concluídas (${completed})`],
          ] as const).map(([value, label]) => <button key={value} type="button" className={filter === value ? "active" : ""} onClick={() => setFilter(value)}>{label}</button>)}
        </nav>
        {loading ? <div className="empty-state"><LoaderCircle className="spin" /> Carregando agenda...</div>
          : visibleAppointments.length === 0 ? <div className="empty-state"><CalendarDays size={27} /><strong>Nenhuma consulta nesta lista</strong><span>Selecione outra data ou filtro para consultar seus atendimentos.</span></div>
            : <div className="appointment-list">{visibleAppointments.map((item) => <AppointmentCard key={item.id} appointment={item} agendaDate={date} onUpdate={updateAppointment} />)}</div>}
      </section>
      <p className="privacy-hint"><ShieldCheck size={15} /> Informações clínicas disponíveis exclusivamente para o profissional responsável.</p>
    </div>
    <footer className="footer">Voll.med · Portal Médico</footer>
  </main>;
}

export default function App() {
  const [session, setSession] = useState<AuthSession | null>(null);
  const [checking, setChecking] = useState(true);
  useEffect(() => {
    if (!doctorApi.hasSession()) { setChecking(false); return; }
    void doctorApi.current().then((current) => {
      if (current.perfil === "MEDICO") setSession(current);
      else doctorApi.logout();
    }).catch(() => doctorApi.logout()).finally(() => setChecking(false));
  }, []);

  async function login(email: string, password: string) {
    const current = await doctorApi.login(email, password);
    if (current.perfil !== "MEDICO") {
      doctorApi.logout();
      throw new Error("Esta conta não possui acesso ao Portal Médico.");
    }
    setSession(current);
  }

  if (checking) return <main className="auth-page"><div className="feedback-card"><LoaderCircle className="spin" />Validando sua sessão…</div></main>;
  if (!session) return <LoginPage onLogin={login} />;
  return <DoctorWorkspace session={session} onLogout={() => { doctorApi.logout(); setSession(null); }} />;
}
