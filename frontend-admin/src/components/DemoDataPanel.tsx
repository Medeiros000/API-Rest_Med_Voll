import { Check, Database, LoaderCircle, RotateCcw, Sparkles, Trash2 } from "lucide-react";
import { useState } from "react";
import { ApiError, clinicApi } from "../api";
import { useClinicData } from "../data/ClinicDataContext";

export default function DemoDataPanel({ compact = false }: { compact?: boolean }) {
  const { demoStatus, demoAvailable, demoError, refresh } = useClinicData();
  const [busy, setBusy] = useState(false);
  const [confirmRemoval, setConfirmRemoval] = useState(false);
  const [feedback, setFeedback] = useState<{ text: string; error: boolean } | null>(null);

  async function runAction(action: "seed" | "clear") {
    setBusy(true);
    setFeedback(null);
    setConfirmRemoval(false);
    try {
      const result =
        action === "seed"
          ? await clinicApi.seedDemoData()
          : await clinicApi.clearDemoData();
      await refresh();
      setFeedback({ text: result.message, error: false });
    } catch (reason) {
      setFeedback({
        text:
          reason instanceof ApiError || reason instanceof Error
            ? reason.message
            : "Não foi possível concluir a operação.",
        error: true,
      });
    } finally {
      setBusy(false);
    }
  }

  return (
    <section className={`demo-panel${compact ? " demo-panel--compact" : ""}`}>
      <div className="demo-panel-copy">
        <div className="demo-panel-icon"><Database size={20} aria-hidden="true" /></div>
        <div>
          <div className="eyebrow">AMBIENTE DE DEMONSTRAÇÃO</div>
          <h2>Explore a clínica com dados fictícios</h2>
          <p>
            Carregue uma amostra de pacientes, profissionais e consultas com evoluções clínicas sintéticas.
          </p>
          {demoStatus?.populated && (
            <div className="demo-counts" aria-label="Registros de demonstração">
              <span>{demoStatus.pacientes} pacientes</span>
              <span>{demoStatus.medicos} profissionais</span>
              <span>{demoStatus.consultas} consultas</span>
            </div>
          )}
        </div>
      </div>
      <div className="demo-actions">
        <button
          className="button button--primary"
          onClick={() => void runAction("seed")}
          disabled={busy || !demoAvailable}
        >
          {busy ? <LoaderCircle className="spin" size={17} /> : <Sparkles size={17} />}
          Carregar dados
        </button>
        {!confirmRemoval ? (
          <button
            className="button button--quiet-danger"
            onClick={() => setConfirmRemoval(true)}
            disabled={busy || !demoAvailable || !demoStatus?.populated}
          >
            <Trash2 size={16} />
            Remover dados
          </button>
        ) : (
          <div className="confirm-removal">
            <span>Remover somente registros marcados como demonstração?</span>
            <button
              className="button button--danger"
              onClick={() => void runAction("clear")}
              disabled={busy}
            >
              Confirmar remoção
            </button>
            <button className="text-button" onClick={() => setConfirmRemoval(false)}>
              Cancelar
            </button>
          </div>
        )}
      </div>
      {feedback && (
        <div
          className={`demo-feedback${feedback.error ? " demo-feedback--error" : ""}`}
          role={feedback.error ? "alert" : "status"}
          aria-live="polite"
        >
          {feedback.error ? <RotateCcw size={15} /> : <Check size={15} />}
          {feedback.text}
        </div>
      )}
      {demoError && <p className="inline-error" role="alert">{demoError}</p>}
      {!demoAvailable && (
        <p className="inline-notice" role="status">
          A função de demonstração está desativada neste ambiente.
        </p>
      )}
    </section>
  );
}
