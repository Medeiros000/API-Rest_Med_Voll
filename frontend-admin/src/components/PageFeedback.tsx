import { AlertCircle, LoaderCircle, RotateCw } from "lucide-react";

export function LoadingState({ label = "Carregando informações clínicas..." }: { label?: string }) {
  return (
    <div className="feedback-card" role="status" aria-live="polite">
      <LoaderCircle className="spin" size={20} />
      <span>{label}</span>
    </div>
  );
}

export function ErrorState({
  message,
  onRetry,
}: {
  message: string;
  onRetry: () => void;
}) {
  return (
    <div className="error-card" role="alert">
      <AlertCircle size={20} />
      <div>
        <strong>Não foi possível carregar os dados</strong>
        <p>{message}</p>
        <button className="text-button" onClick={onRetry}>
          <RotateCw size={14} /> Tentar novamente
        </button>
      </div>
    </div>
  );
}
