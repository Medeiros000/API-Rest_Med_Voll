import { CheckCircle2, Database, Globe2, ShieldCheck } from "lucide-react";
import DemoDataPanel from "../components/DemoDataPanel";

export default function SettingsPage() {
  return (
    <div className="page-stack">
      <div className="page-intro-row">
        <div>
          <p className="eyebrow">PREFERÊNCIAS DO AMBIENTE</p>
          <h2>Configurações</h2>
          <p className="welcome-subtitle">Ajustes e ferramentas para este ambiente da clínica.</p>
        </div>
      </div>

      <DemoDataPanel />

      <section className="content-card settings-card">
        <div className="section-heading">
          <div>
            <div className="eyebrow">PLATAFORMA</div>
            <h2>Informações do ambiente</h2>
          </div>
        </div>
        <div className="settings-list">
          <div className="settings-row">
            <div className="settings-row-icon"><Globe2 size={18} /></div>
            <div><strong>Conexão com a API</strong><span>Dados carregados por REST a partir do serviço backend.</span></div>
            <span className="settings-value"><CheckCircle2 size={15} /> Configurada</span>
          </div>
          <div className="settings-row">
            <div className="settings-row-icon"><ShieldCheck size={18} /></div>
            <div><strong>Privacidade</strong><span>CPFs são mascarados nas tabelas de pacientes.</span></div>
            <span className="settings-value">Ativa</span>
          </div>
          <div className="settings-row">
            <div className="settings-row-icon"><Database size={18} /></div>
            <div><strong>Dados de demonstração</strong><span>Somente registros sinalizados podem ser removidos pelo painel.</span></div>
            <span className="settings-value">Controlável</span>
          </div>
        </div>
      </section>
    </div>
  );
}
