import type {
  ApiPage,
  Appointment,
  DemoSeedStatus,
  Doctor,
  OperationalAppointment,
  OperationalDashboard,
  Patient,
} from "./types";

const apiBaseUrl = (import.meta.env.VITE_API_BASE_URL ?? "http://localhost:8080")
  .replace(/\/+$/, "");
const tokenKey = "vollmed-admin-token";

export interface AuthSession {
  token: string | null;
  perfil: "ADMIN" | "MEDICO" | "PACIENTE";
  nome: string;
  login: string;
}

export class ApiError extends Error {
  constructor(
    message: string,
    readonly status: number,
  ) {
    super(message);
    this.name = "ApiError";
  }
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
    throw new ApiError(
      "Não foi possível conectar à API. Confira se o backend está ativo.",
      0,
    );
  }

  if (!response.ok) {
    const body = await response.text();
    let message = `A API respondeu com erro ${response.status}.`;
    if (body) {
      try {
        const detail: unknown = JSON.parse(body);
        if (typeof detail === "object" && detail !== null) {
          const value = detail as Record<string, unknown>;
          const description = value.detail ?? value.message ?? value.error;
          if (typeof description === "string") message = description;
        } else {
          message = body;
        }
      } catch {
        message = body;
      }
    }
    throw new ApiError(message, response.status);
  }

  return response.json() as Promise<T>;
}

async function fetchPage<T>(path: string): Promise<T[]> {
  const result = await request<ApiPage<T> | T[]>(path);
  return Array.isArray(result) ? result : result.content;
}

export const clinicApi = {
  login: async (login: string, senha: string) => {
    const session = await request<AuthSession>("/login", {
      method: "POST",
      body: JSON.stringify({ login, senha }),
    });
    if (!session.token) throw new ApiError("A API não retornou um token de acesso.", 500);
    sessionStorage.setItem(tokenKey, session.token);
    return session;
  },
  currentUser: () => request<AuthSession>("/api/auth/me"),
  logout: () => sessionStorage.removeItem(tokenKey),
  hasSession: () => Boolean(sessionStorage.getItem(tokenKey)),
  doctors: () => fetchPage<Doctor>("/medicos?page=0&size=100&sort=nome,asc"),
  patients: () => fetchPage<Patient>("/pacientes?page=0&size=100&sort=nome,asc"),
  appointments: () =>
    fetchPage<Appointment>("/consultas?page=0&size=100&sort=data,asc&sort=hora,asc"),
  operationalDashboard: (date: string) =>
    request<OperationalDashboard>(`/api/admin/dashboard?data=${encodeURIComponent(date)}`),
  operationalAppointments: (filters: {
    data: string;
    medicoId?: number;
    andamento?: string;
    prioritario?: boolean;
  }) => {
    const query = new URLSearchParams({ data: filters.data });
    if (filters.medicoId) query.set("medicoId", String(filters.medicoId));
    if (filters.andamento) query.set("andamento", filters.andamento);
    if (filters.prioritario !== undefined) query.set("prioritario", String(filters.prioritario));
    return request<OperationalAppointment[]>(`/api/admin/consultas?${query}`);
  },
  setAppointmentPriority: (id: number, prioritario: boolean, motivo: string) =>
    request<OperationalAppointment>(`/api/admin/consultas/${id}/prioridade`, {
      method: "PATCH",
      body: JSON.stringify({ prioritario, motivo }),
    }),
  reassignAppointment: (id: number, medicoId: number, motivo: string) =>
    request<OperationalAppointment>(`/api/admin/consultas/${id}/medico`, {
      method: "PATCH",
      body: JSON.stringify({ medicoId, motivo }),
    }),
  demoStatus: () => request<DemoSeedStatus>("/api/seed"),
  seedDemoData: () =>
    request<DemoSeedStatus>("/api/seed", { method: "POST" }),
  clearDemoData: () =>
    request<DemoSeedStatus>("/api/seed", { method: "DELETE" }),
};
