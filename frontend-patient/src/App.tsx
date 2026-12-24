import {
  ArrowRight, CalendarCheck2, CalendarPlus, Check, Clock3, HeartPulse, LoaderCircle,
  LogOut, Moon, ShieldCheck, Sun, UserRound,
} from "lucide-react";
import { useCallback, useEffect, useMemo, useState, type FormEvent, type PropsWithChildren } from "react";
import { Link, NavLink, Navigate, Outlet, Route, Routes } from "react-router-dom";
import { patientApi, type Appointment, type AuthSession, type ClinicalDocument, type Doctor } from "./api";
import { useTheme } from "./theme";

interface PortalData {
  doctors: Doctor[];
  specialties: string[];
  appointments: Appointment[];
  documents: ClinicalDocument[];
  loading: boolean;
  error: string | null;
  refresh: () => Promise<void>;
}

function ThemeButton() {
  const { theme, toggle } = useTheme();
  return (
    <button className="icon-button" type="button" onClick={toggle} aria-label={`Ativar tema ${theme === "dark" ? "claro" : "escuro"}`}>
      {theme === "dark" ? <Sun size={18} /> : <Moon size={18} />}
    </button>
  );
}

function Brand() {
  return <Link className="brand" to="/" aria-label="Voll.med, Portal do Paciente">
    <span className="brand-mark"><HeartPulse size={22} strokeWidth={2.2} /></span>
    <span><strong>voll<span>.med</span></strong><small>PORTAL DO PACIENTE</small></span>
  </Link>;
}

function AuthPage({ onAuthenticated }: { onAuthenticated: (session: AuthSession) => void }) {
  const [mode, setMode] = useState<"login" | "register">("login");
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [form, setForm] = useState({
    nome: "", email: "", telefone: "", cpf: "", senha: "",
    logradouro: "", bairro: "", cep: "", numero: "", complemento: "", cidade: "", uf: "",
  });

  function update(field: keyof typeof form, value: string) {
    setForm((current) => ({ ...current, [field]: value }));
  }

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setBusy(true);
    setError(null);
    try {
      const session = mode === "login"
        ? await patientApi.login(form.email, form.senha)
        : await patientApi.register(form);
      if (session.perfil !== "PACIENTE") {
        patientApi.logout();
        throw new Error("Esta conta não possui acesso ao Portal do Paciente.");
      }
      onAuthenticated(session);
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : "Não foi possível concluir o acesso.");
    } finally {
      setBusy(false);
    }
  }

  return (
    <main className="auth-page">
      <section className="auth-card">
        <div className="auth-head"><Brand /><ThemeButton /></div>
        <p className="eyebrow">CUIDADO CONECTADO</p>
        <h1>{mode === "login" ? "Bem-vindo(a) de volta" : "Crie sua conta de paciente"}</h1>
        <p className="auth-copy">Acompanhe seus horários e cuide da sua saúde com tranquilidade.</p>
        <div className="auth-tabs" role="tablist">
          <button type="button" role="tab" aria-selected={mode === "login"} className={mode === "login" ? "active" : ""} onClick={() => { setMode("login"); setError(null); }}>Entrar</button>
          <button type="button" role="tab" aria-selected={mode === "register"} className={mode === "register" ? "active" : ""} onClick={() => { setMode("register"); setError(null); }}>Criar conta</button>
        </div>
        <form className="form-grid" onSubmit={(event) => void submit(event)}>
          {mode === "register" && <>
            <label className="full">Nome completo<input required maxLength={100} autoComplete="name" value={form.nome} onChange={(event) => update("nome", event.target.value)} /></label>
            <label>E-mail<input required type="email" autoComplete="email" value={form.email} onChange={(event) => update("email", event.target.value)} /></label>
            <label>Telefone<input required autoComplete="tel" value={form.telefone} onChange={(event) => update("telefone", event.target.value)} /></label>
            <label>CPF<input required inputMode="numeric" minLength={11} maxLength={14} value={form.cpf} onChange={(event) => update("cpf", event.target.value)} /></label>
            <label>Senha<input required type="password" autoComplete="new-password" minLength={10} value={form.senha} onChange={(event) => update("senha", event.target.value)} /></label>
            <label className="full">Endereço<input required autoComplete="street-address" value={form.logradouro} onChange={(event) => update("logradouro", event.target.value)} /></label>
            <label>Bairro<input required value={form.bairro} onChange={(event) => update("bairro", event.target.value)} /></label>
            <label>Número<input required value={form.numero} onChange={(event) => update("numero", event.target.value)} /></label>
            <label>CEP<input required autoComplete="postal-code" value={form.cep} onChange={(event) => update("cep", event.target.value)} /></label>
            <label>Complemento<input value={form.complemento} onChange={(event) => update("complemento", event.target.value)} /></label>
            <label>Cidade<input required autoComplete="address-level2" value={form.cidade} onChange={(event) => update("cidade", event.target.value)} /></label>
            <label>UF<input required maxLength={2} autoComplete="address-level1" value={form.uf} onChange={(event) => update("uf", event.target.value.toUpperCase())} /></label>
          </>}
          {mode === "login" && <label className="full">E-mail<input required type="email" autoComplete="username" value={form.email} onChange={(event) => update("email", event.target.value)} /></label>}
          {mode === "login" && <label className="full">Senha<input required type="password" autoComplete="current-password" value={form.senha} onChange={(event) => update("senha", event.target.value)} /></label>}
          {error && <p className="form-error full" role="alert">{error}</p>}
          <button className="primary-button full" disabled={busy}>
            {busy ? <LoaderCircle className="spin" size={17} /> : <ArrowRight size={17} />}
            {mode === "login" ? "Entrar com segurança" : "Criar conta e continuar"}
          </button>
        </form>
        <div className="privacy-note"><ShieldCheck size={17} /><span>Seus dados são tratados com privacidade e usados para organizar seu atendimento.</span></div>
      </section>
    </main>
  );
}

function PatientApp({ session, onLogout }: { session: AuthSession; onLogout: () => void }) {
  const [appointments, setAppointments] = useState<Appointment[]>([]);
  const [doctors, setDoctors] = useState<Doctor[]>([]);
  const [specialties, setSpecialties] = useState<string[]>([]);
  const [documents, setDocuments] = useState<ClinicalDocument[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const refresh = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const [nextAppointments, nextDoctors, nextSpecialties, nextDocuments] = await Promise.all([
        patientApi.appointments(), patientApi.doctors(), patientApi.specialties(), patientApi.documents(),
      ]);
      setAppointments(nextAppointments);
      setDoctors(nextDoctors);
      setSpecialties(nextSpecialties);
      setDocuments(nextDocuments);
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : "Não foi possível carregar sua área.");
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => { void refresh(); }, [refresh]);

  const data = useMemo<PortalData>(() => ({
    appointments, doctors, specialties, documents, loading, error, refresh,
  }), [appointments, doctors, specialties, documents, loading, error, refresh]);

  return (
    <PortalDataContext.Provider value={data}>
      <Routes>
        <Route element={<PortalShell session={session} onLogout={onLogout} />}>
          <Route index element={<OverviewPage />} />
          <Route path="agendar" element={<BookingPage />} />
          <Route path="consultas" element={<AppointmentsPage />} />
          <Route path="documentos" element={<DocumentsPage />} />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Route>
      </Routes>
    </PortalDataContext.Provider>
  );
}

import { createContext, useContext } from "react";
const PortalDataContext = createContext<PortalData | null>(null);
function usePortalData() {
  const data = useContext(PortalDataContext);
  if (!data) throw new Error("PortalDataContext ausente.");
  return data;
}

function PortalShell({ session, onLogout }: { session: AuthSession; onLogout: () => void }) {
  return (
    <div className="portal-shell">
      <header className="topbar">
        <Brand />
        <nav className="nav-links" aria-label="Navegação do paciente">
          <NavLink to="/" end>Visão geral</NavLink>
          <NavLink to="/agendar">Agendar consulta</NavLink>
          <NavLink to="/consultas">Minhas consultas</NavLink>
          <NavLink to="/documentos">Documentos</NavLink>
        </nav>
        <div className="topbar-user"><span><UserRound size={16} /> {session.nome}</span><ThemeButton /><button className="icon-button" onClick={onLogout} aria-label="Sair"><LogOut size={17} /></button></div>
      </header>
      <main className="patient-content"><Outlet /></main>
      <footer className="portal-footer">Voll.med · Cuidado conectado, no seu tempo.</footer>
    </div>
  );
}

function OverviewPage() {
  const { appointments, loading, error } = usePortalData();
  const next = appointments.filter((item) => item.andamento === "Agendada"
    || item.andamento === "EmAtendimento"
    || item.andamento === "AguardandoRetorno")
    .sort((a, b) => {
      const aDate = a.andamento === "AguardandoRetorno" && a.dataRetorno ? a.dataRetorno : a.data;
      const bDate = b.andamento === "AguardandoRetorno" && b.dataRetorno ? b.dataRetorno : b.data;
      return `${aDate} ${a.hora}`.localeCompare(`${bDate} ${b.hora}`);
    });
  return (
    <div className="page-stack">
      <section className="welcome-card">
        <div><p className="eyebrow">SUA SAÚDE, COM MAIS SIMPLICIDADE</p><h1>Olá, como podemos cuidar de você?</h1><p>Agende um horário ou confira os próximos passos do seu atendimento.</p></div>
        <div className="welcome-icon"><HeartPulse size={34} /></div>
      </section>
      <div className="quick-grid">
        <Link className="quick-card" to="/agendar"><span className="quick-icon"><CalendarPlus size={21} /></span><strong>Agendar consulta</strong><small>Encontre especialidades e profissionais</small><ArrowRight size={18} /></Link>
        <Link className="quick-card" to="/consultas"><span className="quick-icon quick-icon--green"><CalendarCheck2 size={21} /></span><strong>Minhas consultas</strong><small>{next.length} horário(s) próximo(s)</small><ArrowRight size={18} /></Link>
      </div>
      <section className="surface-card">
        <div className="section-heading"><div><p className="eyebrow">AGENDA</p><h2>Próximo atendimento</h2></div><Link className="text-link" to="/consultas">Ver agenda <ArrowRight size={15} /></Link></div>
        {error && <div className="notice notice--error" role="alert">{error}</div>}
        {loading ? <div className="empty-state"><LoaderCircle className="spin" /> Carregando sua agenda...</div>
          : next[0] ? <AppointmentSummary appointment={next[0]} />
            : <div className="empty-state"><CalendarCheck2 size={25} /><strong>Nenhuma consulta agendada</strong><span>Quando quiser, escolha um profissional para marcar seu próximo horário.</span><Link className="primary-button" to="/agendar">Encontrar um horário</Link></div>}
      </section>
    </div>
  );
}

function AppointmentSummary({ appointment }: { appointment: Appointment }) {
  const appointmentDate = appointment.andamento === "AguardandoRetorno" && appointment.dataRetorno
    ? appointment.dataRetorno
    : appointment.data;
  return <div className="appointment-summary"><div className="appointment-date"><strong>{new Date(`${appointmentDate}T12:00:00`).toLocaleDateString("pt-BR", { day: "2-digit" })}</strong><span>{new Date(`${appointmentDate}T12:00:00`).toLocaleDateString("pt-BR", { month: "short" })}</span></div><div className="appointment-copy"><strong>{appointment.nomeMedico}</strong><span>{appointment.especialidade}</span><small><Clock3 size={14} /> {appointment.andamento === "AguardandoRetorno" ? "Retorno previsto" : `${new Date(`${appointment.data}T12:00:00`).toLocaleDateString("pt-BR", { weekday: "long", day: "2-digit", month: "long" })} · ${appointment.hora}`}</small></div><StatusBadge status={appointment.andamento} /></div>;
}

function BookingPage() {
  const { doctors, specialties, loading, refresh } = usePortalData();
  const [specialty, setSpecialty] = useState("");
  const [doctorId, setDoctorId] = useState("");
  const [date, setDate] = useState("");
  const [time, setTime] = useState("");
  const [appointmentType, setAppointmentType] = useState("PRIMEIRA_CONSULTA");
  const [busy, setBusy] = useState(false);
  const [feedback, setFeedback] = useState<{ text: string; error: boolean } | null>(null);
  const filteredDoctors = specialty ? doctors.filter((doctor) => doctor.especialidade === specialty) : doctors;

  async function book(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setBusy(true);
    setFeedback(null);
    try {
      await patientApi.book({ data: date, hora: time, medicoId: Number(doctorId), tipoAtendimento: appointmentType });
      setFeedback({ text: "Consulta agendada. Enviamos uma confirmação para seu e-mail.", error: false });
      setDate(""); setTime("");
      await refresh();
    } catch (reason) {
      setFeedback({ text: reason instanceof Error ? reason.message : "Não foi possível agendar.", error: true });
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="page-stack">
      <div className="page-title"><p className="eyebrow">NOVO HORÁRIO</p><h1>Agende sua consulta</h1><p>Escolha uma especialidade, profissional e horário disponível.</p></div>
      <section className="surface-card booking-card">
        {loading && doctors.length === 0 ? <div className="empty-state"><LoaderCircle className="spin" /> Carregando profissionais...</div> : doctors.length === 0 ? <div className="notice">Ainda não há profissionais cadastrados. Tente novamente mais tarde.</div> :
          <form className="booking-form" onSubmit={(event) => void book(event)}>
            <label>Especialidade<select value={specialty} onChange={(event) => { setSpecialty(event.target.value); setDoctorId(""); }}><option value="">Todas as especialidades</option>{specialties.map((item) => <option key={item}>{item}</option>)}</select></label>
            <label>Profissional<select required value={doctorId} onChange={(event) => setDoctorId(event.target.value)}><option value="">Selecione um profissional</option>{filteredDoctors.map((doctor) => <option key={doctor.id} value={doctor.id}>{doctor.nome} · {doctor.especialidade}</option>)}</select></label>
            <label>Data<input required type="date" min={new Date().toISOString().slice(0, 10)} value={date} onChange={(event) => setDate(event.target.value)} /></label>
            <label>Horário<select required value={time} onChange={(event) => setTime(event.target.value)}><option value="">Selecione um horário</option>{["08:00", "09:00", "10:00", "11:00", "13:00", "14:00", "15:00", "16:00"].map((item) => <option key={item}>{item}</option>)}</select></label>
            <label>Tipo de atendimento<select value={appointmentType} onChange={(event) => setAppointmentType(event.target.value)}><option value="PRIMEIRA_CONSULTA">Primeira consulta</option><option value="RETORNO">Retorno</option><option value="PRESENCIAL">Presencial</option><option value="TELEMEDICINA">Telemedicina</option></select></label>
            {feedback && <div className={`notice full${feedback.error ? " notice--error" : " notice--success"}`} role={feedback.error ? "alert" : "status"}>{feedback.error ? null : <Check size={16} />}{feedback.text}</div>}
            <button className="primary-button full" disabled={busy}>{busy ? <LoaderCircle className="spin" size={17} /> : <CalendarPlus size={17} />} Confirmar agendamento</button>
          </form>}
      </section>
      <p className="helper-text"><ShieldCheck size={15} /> A disponibilidade é confirmada no momento do agendamento. Você receberá uma confirmação por e-mail.</p>
    </div>
  );
}

function AppointmentsPage() {
  const { appointments, loading, error, refresh } = usePortalData();
  const [busyId, setBusyId] = useState<number | null>(null);
  const [feedback, setFeedback] = useState<{ message: string; error: boolean } | null>(null);
  const [reschedules, setReschedules] = useState<Record<number, { data: string; hora: string }>>({});
  const [ratings, setRatings] = useState<Record<number, { nota: string; comentario: string }>>({});
  const sorted = [...appointments].sort((a, b) => `${a.data} ${a.hora}`.localeCompare(`${b.data} ${b.hora}`));

  async function cancel(id: number) {
    setBusyId(id); setFeedback(null);
    try {
      await patientApi.cancel(id);
      setFeedback({ message: "Consulta cancelada. Enviamos uma atualização por e-mail.", error: false });
      await refresh();
    } catch (reason) {
      setFeedback({ message: reason instanceof Error ? reason.message : "Não foi possível cancelar.", error: true });
    } finally {
      setBusyId(null);
    }
  }

  async function reschedule(id: number) {
    const form = reschedules[id];
    if (!form?.data || !form.hora) return;
    setBusyId(id); setFeedback(null);
    try {
      await patientApi.reschedule(id, form.data, form.hora);
      setFeedback({ message: "Consulta remarcada. Enviamos uma atualização por e-mail.", error: false });
      await refresh();
    } catch (reason) {
      setFeedback({ message: reason instanceof Error ? reason.message : "Não foi possível remarcar.", error: true });
    } finally { setBusyId(null); }
  }

  async function evaluate(id: number) {
    const form = ratings[id];
    if (!form?.nota) return;
    setBusyId(id); setFeedback(null);
    try {
      await patientApi.evaluate(id, Number(form.nota), form.comentario);
      setFeedback({ message: "Obrigado por compartilhar sua avaliação.", error: false });
      await refresh();
    } catch (reason) {
      setFeedback({ message: reason instanceof Error ? reason.message : "Não foi possível enviar a avaliação.", error: true });
    } finally { setBusyId(null); }
  }

  return (
    <div className="page-stack">
      <div className="page-title-row"><div><p className="eyebrow">SEU HISTÓRICO DE CUIDADO</p><h1>Minhas consultas</h1><p>Acompanhe seus horários futuros e atendimentos anteriores.</p></div><Link className="primary-button" to="/agendar"><CalendarPlus size={16} /> Agendar</Link></div>
      {feedback && <div className={`notice ${feedback.error ? "notice--error" : "notice--success"}`} role={feedback.error ? "alert" : "status"}>{feedback.message}</div>}
      {error && <div className="notice notice--error" role="alert">{error}<button onClick={() => void refresh()}>Tentar novamente</button></div>}
      <section className="surface-card appointment-list">
        {loading && appointments.length === 0 ? <div className="empty-state"><LoaderCircle className="spin" /> Carregando consultas...</div> : sorted.length === 0 ? <div className="empty-state"><CalendarCheck2 size={25} /><strong>Seu histórico está vazio</strong><span>As consultas que você agendar aparecerão aqui.</span></div> : sorted.map((appointment) => (
          <article className="appointment-row" key={appointment.id}>
            <div className="appointment-date"><strong>{new Date(`${appointment.data}T12:00:00`).toLocaleDateString("pt-BR", { day: "2-digit" })}</strong><span>{new Date(`${appointment.data}T12:00:00`).toLocaleDateString("pt-BR", { month: "short" })}</span></div>
            <div className="appointment-copy"><strong>{appointment.nomeMedico}</strong><span>{appointment.especialidade}</span><small><Clock3 size={14} /> {appointment.data} · {appointment.hora}</small></div>
            <StatusBadge status={appointment.andamento} />
            {appointment.andamento === "Agendada" && <button className="quiet-button" onClick={() => void cancel(appointment.id)} disabled={busyId === appointment.id}>{busyId === appointment.id ? "Cancelando…" : "Cancelar"}</button>}
            {appointment.andamento === "Agendada" && <div className="reschedule-controls">
              <label>Nova data<input type="date" min={new Date().toISOString().slice(0, 10)} value={reschedules[appointment.id]?.data ?? ""} onChange={(event) => setReschedules((current) => ({ ...current, [appointment.id]: { data: event.target.value, hora: current[appointment.id]?.hora ?? "" } }))} /></label>
              <label>Novo horário<input type="time" value={reschedules[appointment.id]?.hora ?? ""} onChange={(event) => setReschedules((current) => ({ ...current, [appointment.id]: { data: current[appointment.id]?.data ?? "", hora: event.target.value } }))} /></label>
              <button className="quiet-button" disabled={busyId === appointment.id || !reschedules[appointment.id]?.data || !reschedules[appointment.id]?.hora} onClick={() => void reschedule(appointment.id)}>Remarcar</button>
            </div>}
            {appointment.andamento === "Realizada" && appointment.avaliacaoNps === null && <div className="rating-controls">
              <label>Avaliação<select value={ratings[appointment.id]?.nota ?? ""} onChange={(event) => setRatings((current) => ({ ...current, [appointment.id]: { nota: event.target.value, comentario: current[appointment.id]?.comentario ?? "" } }))}><option value="">Nota (0–10)</option>{Array.from({ length: 11 }, (_, note) => <option key={note} value={note}>{note}</option>)}</select></label>
              <label>Comentário<input maxLength={500} value={ratings[appointment.id]?.comentario ?? ""} onChange={(event) => setRatings((current) => ({ ...current, [appointment.id]: { nota: current[appointment.id]?.nota ?? "", comentario: event.target.value } }))} /></label>
              <button className="quiet-button" disabled={busyId === appointment.id || !ratings[appointment.id]?.nota} onClick={() => void evaluate(appointment.id)}>Enviar avaliação</button>
            </div>}
            {appointment.avaliacaoNps !== null && <span className="helper-text">Sua avaliação: {appointment.avaliacaoNps}/10</span>}
            {(appointment.observacoes || appointment.dataRetorno || appointment.evolucoes.length > 0) && <details className="clinical-record">
              <summary>Ver ficha do atendimento</summary>
              {appointment.dataRetorno && <p><strong>Retorno previsto:</strong> {new Date(`${appointment.dataRetorno}T12:00:00`).toLocaleDateString("pt-BR")}</p>}
              {appointment.dataConclusao && <p><strong>Concluída em:</strong> {new Date(`${appointment.dataConclusao}T12:00:00`).toLocaleDateString("pt-BR")}</p>}
              {appointment.observacoes && <p><strong>Observações clínicas:</strong> {appointment.observacoes}</p>}
              {appointment.evolucoes.map((entry) => <section className="patient-evolution" key={entry.id}>
                <small>{new Date(entry.criadaEm).toLocaleString("pt-BR")}</small>
                {entry.evolucao && <p><strong>Evolução:</strong> {entry.evolucao}</p>}
                {entry.orientacoesInformativas && <p><strong>Orientações informativas:</strong> {entry.orientacoesInformativas}</p>}
                {entry.dataRetorno && <p><strong>Retorno indicado:</strong> {new Date(`${entry.dataRetorno}T12:00:00`).toLocaleDateString("pt-BR")}</p>}
                {entry.orientacoesInformativas && <small>Informação de apoio; não substitui uma prescrição médica formal.</small>}
              </section>)}
            </details>}
          </article>
        )) }
      </section>
    </div>
  );
}

function DocumentsPage() {
  const { documents, loading, error, refresh } = usePortalData();
  return (
    <div className="page-stack">
      <div className="page-title"><p className="eyebrow">SEUS DOCUMENTOS CLÍNICOS</p><h1>Receitas e documentos</h1><p>Documentos disponibilizados após a conclusão do atendimento.</p></div>
      {error && <div className="notice notice--error" role="alert">{error}<button onClick={() => void refresh()}>Tentar novamente</button></div>}
      <section className="surface-card appointment-list">
        {loading ? <div className="empty-state"><LoaderCircle className="spin" /> Carregando documentos...</div>
          : documents.length === 0 ? <div className="empty-state"><ShieldCheck size={25} /><strong>Nenhum documento disponível</strong><span>Quando o profissional emitir uma receita, atestado ou pedido, ele aparecerá aqui.</span></div>
            : documents.map((document) => <article className="appointment-row" key={document.id}>
              <div className="appointment-copy"><strong>{document.titulo}</strong><span>{document.tipo} · {document.medico}</span><small>{new Date(document.criadoEm).toLocaleString("pt-BR")}</small><p>{document.conteudo}</p></div>
            </article>)}
      </section>
    </div>
  );
}

function StatusBadge({ status }: { status: string }) {
  const labels: Record<string, string> = { Agendada: "Agendada", EmAtendimento: "Em atendimento", AguardandoRetorno: "Aguardando retorno", Realizada: "Realizada", Cancelada: "Cancelada", Remarcada: "Remarcada" };
  return <span className={`status-badge status-${status.toLowerCase()}`}>{labels[status] ?? status}</span>;
}

function Loading({ children }: PropsWithChildren) {
  return <main className="auth-page"><div className="feedback-card"><LoaderCircle className="spin" />{children}</div></main>;
}

export default function App() {
  const [session, setSession] = useState<AuthSession | null>(null);
  const [checking, setChecking] = useState(true);
  useEffect(() => {
    if (!patientApi.hasSession()) { setChecking(false); return; }
    void patientApi.current().then((current) => {
      if (current.perfil === "PACIENTE") setSession(current);
      else patientApi.logout();
    }).catch(() => patientApi.logout()).finally(() => setChecking(false));
  }, []);

  if (checking) return <Loading>Validando sua sessão…</Loading>;
  if (!session) return <AuthPage onAuthenticated={setSession} />;
  return <PatientApp session={session} onLogout={() => { patientApi.logout(); setSession(null); }} />;
}
