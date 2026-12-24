const apiBaseUrl = (import.meta.env.VITE_API_BASE_URL ?? "http://localhost:8080").replace(/\/+$/, "");
const tokenKey = "vollmed-doctor-token";

export interface AuthSession {
  token: string | null;
  perfil: "ADMIN" | "MEDICO" | "PACIENTE";
  nome: string;
  login: string;
}

export interface Appointment {
  id: number;
  data: string;
  hora: string;
  andamento: string;
  medicoId: number;
  nomeMedico: string;
  especialidade: string;
  nomePaciente: string;
  observacoes: string;
  dataRetorno: string | null;
  dataConclusao: string | null;
  evolucoes: ClinicalEvolution[];
  prioritario: boolean;
  motivoPrioridade: string | null;
}

export interface DoctorShift {
  id: number | null;
  inicioEm: string | null;
  fimEm: string | null;
  ativo: boolean;
}

export interface ClinicalDocument {
  id: number;
  consultaId: number;
  tipo: string;
  titulo: string;
  conteudo: string;
  medico: string;
  criadoEm: string;
}

export interface ClinicalEvolution {
  id: number;
  criadaEm: string;
  evolucao: string;
  orientacoesInformativas: string;
  dataRetorno: string | null;
}

async function request<T>(path: string, init?: RequestInit): Promise<T> {
  let response: Response;
  try {
    response = await fetch(`${apiBaseUrl}${path}`, {
      ...init,
      headers: {
        Accept: "application/json",
        ...(sessionStorage.getItem(tokenKey)
          ? { Authorization: `Bearer ${sessionStorage.getItem(tokenKey)}` }
          : {}),
        ...(init?.body ? { "Content-Type": "application/json" } : {}),
        ...init?.headers,
      },
    });
  } catch {
    throw new Error("Não foi possível conectar à API. Verifique se o serviço está disponível.");
  }
  if (!response.ok) {
    const body = await response.text();
    let message = `A API respondeu com erro ${response.status}.`;
    if (body) {
      try {
        const detail: unknown = JSON.parse(body);
        if (typeof detail === "object" && detail !== null) {
          const value = detail as Record<string, unknown>;
          if (typeof value.detail === "string") message = value.detail;
          else if (typeof value.message === "string") message = value.message;
        }
      } catch {
        message = body;
      }
    }
    throw new Error(message);
  }
  return response.json() as Promise<T>;
}

export const doctorApi = {
  login: async (login: string, senha: string) => {
    const session = await request<AuthSession>("/login", {
      method: "POST",
      body: JSON.stringify({ login, senha }),
    });
    if (!session.token) throw new Error("A API não retornou um token de acesso.");
    sessionStorage.setItem(tokenKey, session.token);
    return session;
  },
  current: () => request<AuthSession>("/api/auth/me"),
  agenda: (date: string) => request<Appointment[]>(`/api/medico/me/consultas?data=${encodeURIComponent(date)}`),
  shift: () => request<DoctorShift>("/api/medico/me/turno"),
  startShift: () => request<DoctorShift>("/api/medico/me/turno/iniciar", { method: "POST" }),
  endShift: () => request<DoctorShift>("/api/medico/me/turno/encerrar", { method: "POST" }),
  update: (
    id: number,
    andamento: string,
    details: {
      evolucao?: string;
      orientacoesInformativas?: string;
      dataRetorno?: string;
    } = {},
  ) =>
    request<Appointment>(`/api/medico/me/consultas/${id}`, {
      method: "PATCH",
      body: JSON.stringify({ andamento, ...details }),
    }),
  setPriority: (id: number, prioritario: boolean, motivo: string) =>
    request<Appointment>(`/api/medico/me/consultas/${id}/prioridade`, {
      method: "PATCH",
      body: JSON.stringify({ prioritario, motivo }),
    }),
  documents: (id: number) =>
    request<ClinicalDocument[]>(`/api/medico/me/consultas/${id}/documentos`),
  createDocument: (id: number, document: Pick<ClinicalDocument, "tipo" | "titulo" | "conteudo">) =>
    request<ClinicalDocument>(`/api/medico/me/consultas/${id}/documentos`, {
      method: "POST",
      body: JSON.stringify(document),
    }),
  hasSession: () => Boolean(sessionStorage.getItem(tokenKey)),
  logout: () => sessionStorage.removeItem(tokenKey),
};
