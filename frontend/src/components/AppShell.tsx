import {
  Activity,
  CalendarDays,
  ChevronDown,
  HeartPulse,
  LayoutDashboard,
  LogOut,
  Menu,
  Settings,
  ShieldCheck,
  UsersRound,
  X,
  type LucideIcon,
} from "lucide-react";
import { NavLink, Outlet, useLocation } from "react-router-dom";
import { useState } from "react";
import ThemeToggle from "./ThemeToggle";
import type { AuthSession } from "../api";

const navigation: { to: string; label: string; icon: LucideIcon }[] = [
  { to: "/", label: "Visão geral", icon: LayoutDashboard },
  { to: "/pacientes", label: "Pacientes", icon: UsersRound },
  { to: "/consultas", label: "Agendamentos", icon: CalendarDays },
];

const titles: Record<string, string> = {
  "/": "Visão geral",
  "/pacientes": "Pacientes",
  "/consultas": "Agendamentos",
  "/configuracoes": "Configurações",
  "/404": "Página não encontrada",
};

export default function AppShell({
  user,
  onLogout,
}: {
  user: AuthSession;
  onLogout: () => void;
}) {
  const [menuOpen, setMenuOpen] = useState(false);
  const location = useLocation();

  return (
    <div className="app-shell">
      {menuOpen && (
        <button
          className="sidebar-backdrop"
          aria-label="Fechar menu"
          onClick={() => setMenuOpen(false)}
        />
      )}
      <aside className={`sidebar${menuOpen ? " sidebar--open" : ""}`}>
        <div className="brand">
          <div className="brand-mark" aria-hidden="true">
            <HeartPulse size={22} strokeWidth={2.2} />
          </div>
          <div>
            <span className="brand-name">voll<span>.med</span></span>
            <span className="brand-caption">GESTÃO CLÍNICA</span>
          </div>
          <button
            className="icon-button sidebar-close"
            aria-label="Fechar menu"
            onClick={() => setMenuOpen(false)}
          >
            <X size={19} />
          </button>
        </div>

        <div className="workspace-switcher">
          <div className="workspace-avatar">V</div>
          <div className="workspace-copy">
            <strong>Clínica Voll</strong>
            <span>Unidade central</span>
          </div>
          <ChevronDown size={16} aria-hidden="true" />
        </div>

        <nav className="main-nav" aria-label="Navegação principal">
          <span className="nav-section-label">MENU PRINCIPAL</span>
          {navigation.map(({ to, label, icon: Icon }) => (
            <NavLink
              key={to}
              to={to}
              end={to === "/"}
              className={({ isActive }) =>
                `nav-link${isActive ? " nav-link--active" : ""}`
              }
              onClick={() => setMenuOpen(false)}
            >
              <Icon size={18} strokeWidth={1.9} aria-hidden="true" />
              <span>{label}</span>
              {to === "/consultas" && (
                <span className="nav-count" aria-label="agenda clínica">
                  <Activity size={13} />
                </span>
              )}
            </NavLink>
          ))}
          <span className="nav-section-label nav-section-label--spaced">
            SISTEMA
          </span>
          <NavLink
            to="/configuracoes"
            className={({ isActive }) =>
              `nav-link${isActive ? " nav-link--active" : ""}`
            }
            onClick={() => setMenuOpen(false)}
          >
            <Settings size={18} strokeWidth={1.9} aria-hidden="true" />
            <span>Configurações</span>
          </NavLink>
        </nav>

        <div className="sidebar-footer">
          <div className="privacy-note">
            <ShieldCheck size={17} aria-hidden="true" />
            <div>
              <strong>Ambiente protegido</strong>
              <span>Seus dados permanecem privados</span>
            </div>
          </div>
          <div className="user-profile">
            <div className="user-avatar">MC</div>
            <div className="user-copy">
              <strong>{user.nome}</strong>
              <span>Administradora</span>
            </div>
            <button className="icon-button profile-menu" aria-label="Sair do portal" onClick={onLogout}>
              <LogOut size={16} />
            </button>
          </div>
        </div>
      </aside>

      <main className="main-area">
        <header className="topbar">
          <div className="topbar-heading">
            <button
              className="icon-button mobile-menu"
              aria-label={menuOpen ? "Fechar menu" : "Abrir menu"}
              onClick={() => setMenuOpen((open) => !open)}
            >
              <Menu size={21} />
            </button>
            <div>
              <div className="breadcrumb">Clínica Voll <span>/</span> {titles[location.pathname] ?? "Voll.med"}</div>
              <h1>{titles[location.pathname] ?? "Voll.med"}</h1>
            </div>
          </div>
          <div className="topbar-actions">
            <ThemeToggle />
            <div className="date-chip">
              <CalendarDays size={16} aria-hidden="true" />
              <span>{new Intl.DateTimeFormat("pt-BR", { dateStyle: "long" }).format(new Date())}</span>
            </div>
            <div className="topbar-status"><span /> Sistema operacional</div>
            <button className="icon-button topbar-logout" onClick={onLogout} aria-label="Sair">
              <LogOut size={17} />
            </button>
          </div>
        </header>
        <div className="page-content">
          <Outlet />
        </div>
        <footer className="app-footer">
          <span>Voll.med <span className="footer-dot">•</span> Cuidado conectado, gestão inteligente</span>
          <span>Ambiente de demonstração</span>
        </footer>
      </main>
    </div>
  );
}
