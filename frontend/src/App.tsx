import { Navigate, Route, Routes } from "react-router-dom";
import { useEffect, useState } from "react";
import AdminLogin from "./components/AdminLogin";
import AppShell from "./components/AppShell";
import AppointmentsPage from "./pages/AppointmentsPage";
import DashboardPage from "./pages/DashboardPage";
import NotFoundPage from "./pages/NotFoundPage";
import PatientsPage from "./pages/PatientsPage";
import SettingsPage from "./pages/SettingsPage";
import { clinicApi, type AuthSession } from "./api";
import { ClinicDataProvider } from "./data/ClinicDataContext";

export default function App() {
  const [user, setUser] = useState<AuthSession | null>(null);
  const [checking, setChecking] = useState(true);

  useEffect(() => {
    if (!clinicApi.hasSession()) {
      setChecking(false);
      return;
    }
    void clinicApi.currentUser()
      .then((session) => {
        if (session.perfil === "ADMIN") setUser(session);
        else clinicApi.logout();
      })
      .catch(() => clinicApi.logout())
      .finally(() => setChecking(false));
  }, []);

  async function login(credentials: { login: string; senha: string }) {
    const session = await clinicApi.login(credentials.login, credentials.senha);
    if (session.perfil !== "ADMIN") {
      clinicApi.logout();
      throw new Error("Esta conta não possui acesso administrativo.");
    }
    setUser(session);
  }

  async function prepareDemo() {
    await clinicApi.seedDemoData();
    await login({ login: "admin@vollmed.demo.invalid", senha: "Demo@12345" });
  }

  if (checking) {
    return <main className="auth-page"><div className="feedback-card">Validando sessão…</div></main>;
  }
  if (!user) return <AdminLogin onLogin={login} onPrepareDemo={prepareDemo} />;

  return (
    <ClinicDataProvider>
      <Routes>
        <Route element={<AppShell user={user} onLogout={() => { clinicApi.logout(); setUser(null); }} />}>
          <Route index element={<DashboardPage />} />
          <Route path="pacientes" element={<PatientsPage />} />
          <Route path="consultas" element={<AppointmentsPage />} />
          <Route path="configuracoes" element={<SettingsPage />} />
          <Route path="404" element={<NotFoundPage />} />
          <Route path="*" element={<Navigate to="/404" replace />} />
        </Route>
      </Routes>
    </ClinicDataProvider>
  );
}
