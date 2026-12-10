import { ArrowLeft, HeartPulse } from "lucide-react";
import { Link } from "react-router-dom";

export default function NotFoundPage() {
  return (
    <div className="not-found">
      <div className="not-found-mark"><HeartPulse size={25} /></div>
      <span className="eyebrow">ERRO 404</span>
      <h2>Não encontramos esta página</h2>
      <p>O endereço pode ter sido alterado ou não está disponível nesta área da clínica.</p>
      <Link to="/" className="button button--primary"><ArrowLeft size={16} /> Voltar à visão geral</Link>
    </div>
  );
}
