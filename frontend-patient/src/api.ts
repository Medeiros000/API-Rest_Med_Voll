const apiBaseUrl = (import.meta.env.VITE_API_BASE_URL ?? "http://localhost:8080").replace(/\/+$/, "");
const tokenKey = "vollmed-patient-token";

export interface AuthSession {
  token: string | null;
  perfil: "ADMIN" | "MEDICO" | "PACIENTE";
  nome: string;
  login: string;
}

export interface Doctor {
  id: number;
  nome: string;
  especialidade: string;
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
  tipoAtendimento: string;
  avaliacaoNps: number | null;
  comentarioNps: string | null;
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

export const patientApi = {
  login: async (login: string, senha: string) => {
    const session = await request<AuthSession>("/login", {
      method: "POST",
      body: JSON.stringify({ login, senha }),
    });
    if (!session.token) throw new Error("A API não retornou um token de acesso.");
    sessionStorage.setItem(tokenKey, session.token);
    return session;
  },
  register: async (data: Record<string, string>) => {
    const session = await request<AuthSession>("/api/auth/register", {
      method: "POST",
      body: JSON.stringify(data),
    });
    if (!session.token) throw new Error("A API não retornou um token de acesso.");
    sessionStorage.setItem(tokenKey, session.token);
    return session;
  },
  current: () => request<AuthSession>("/api/auth/me"),
  doctors: (specialty?: string) =>
    request<Doctor[]>(`/api/catalogo/medicos${specialty ? `?especialidade=${encodeURIComponent(specialty)}` : ""}`),
  specialties: () => request<string[]>("/api/catalogo/especialidades"),
  appointments: () => request<Appointment[]>("/api/paciente/me/consultas"),
  book: (data: { data: string; hora: string; medicoId: number; observacoes?: string; tipoAtendimento?: string }) =>
    request<Appointment>("/api/paciente/me/consultas", { method: "POST", body: JSON.stringify(data) }),
  cancel: (id: number) =>
    request<Appointment>(`/api/paciente/me/consultas/${id}`, { method: "DELETE" }),
  reschedule: (id: number, data: string, hora: string) =>
    request<Appointment>(`/api/paciente/me/consultas/${id}/remarcar`, {
      method: "PATCH",
      body: JSON.stringify({ data, hora }),
    }),
  evaluate: (id: number, nota: number, comentario: string) =>
    request<Appointment>(`/api/paciente/me/consultas/${id}/avaliacao`, {
      method: "POST",
      body: JSON.stringify({ nota, comentario }),
    }),
  documents: () => request<ClinicalDocument[]>("/api/paciente/me/documentos"),
  hasSession: () => Boolean(sessionStorage.getItem(tokenKey)),
  logout: () => sessionStorage.removeItem(tokenKey),
};
