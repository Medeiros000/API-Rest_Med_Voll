import { ArrowRight, HeartPulse, LoaderCircle, Sparkles } from "lucide-react";
import { useState, type FormEvent } from "react";
import ThemeToggle from "./ThemeToggle";

export interface AdminCredentials {
  login: string;
  senha: string;
}

export default function AdminLogin({
  onLogin,
  onPrepareDemo,
}: {
  onLogin: (credentials: AdminCredentials) => Promise<void>;
  onPrepareDemo: () => Promise<void>;
}) {
  const [login, setLogin] = useState("");
  const [senha, setSenha] = useState("");
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<string | null>(null);

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setBusy(true);
    setError(null);
    try {
      await onLogin({ login, senha });
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : "Não foi possível entrar.");
    } finally {
      setBusy(false);
    }
  }

  async function prepareDemo() {
    setBusy(true);
    setError(null);
    try {
      await onPrepareDemo();
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : "Não foi possível preparar a demonstração.");
    } finally {
      setBusy(false);
    }
  }

  return (
    <main className="auth-page">
      <section className="auth-card">
        <div className="auth-theme"><ThemeToggle /></div>
        <div className="auth-brand">
          <div className="brand-mark"><HeartPulse size={22} strokeWidth={2.2} /></div>
          <div><strong>voll<span>.med</span></strong><small>PORTAL ADMINISTRATIVO</small></div>
        </div>
        <p className="eyebrow">GESTÃO CLÍNICA</p>
        <h1>Acesse sua clínica</h1>
        <p className="auth-description">Entre com uma conta administrativa para gerenciar a operação.</p>
        <form className="auth-form" onSubmit={(event) => void submit(event)}>
          <label>E-mail
            <input autoComplete="username" type="email" required value={login} onChange={(event) => setLogin(event.target.value)} />
          </label>
          <label>Senha
            <input autoComplete="current-password" type="password" required value={senha} onChange={(event) => setSenha(event.target.value)} />
          </label>
          {error && <p className="auth-error" role="alert">{error}</p>}
          <button className="button button--primary auth-submit" disabled={busy}>
            {busy ? <LoaderCircle className="spin" size={17} /> : <ArrowRight size={17} />}
            Entrar no portal
          </button>
        </form>
        <div className="auth-divider"><span>ou</span></div>
        <button className="button button--quiet auth-demo" type="button" onClick={() => void prepareDemo()} disabled={busy}>
          <Sparkles size={16} /> Preparar contas de demonstração
        </button>
        <p className="auth-footnote">Acesso protegido por token de sessão. Os dados de demonstração são fictícios.</p>
      </section>
    </main>
  );
}
